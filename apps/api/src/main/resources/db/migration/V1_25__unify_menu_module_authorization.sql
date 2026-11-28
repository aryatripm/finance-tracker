-- 1. Tambah kolom module_id di tabel menus
ALTER TABLE menus ADD COLUMN module_id integer;

ALTER TABLE menus
    ADD CONSTRAINT fk_menus_module_id FOREIGN KEY (module_id)
    REFERENCES modules (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION;

-- 2. Migrasi data existing: hubungkan menus ke modules
-- Cocokkan nama menu dengan nama module (case-insensitive)
UPDATE menus m SET module_id = (
    SELECT mod.id FROM modules mod 
    WHERE UPPER(mod.name) = UPPER(m.name)
    AND (mod.is_deleted = false OR mod.is_deleted IS NULL)
    LIMIT 1
) WHERE m.module_id IS NULL AND (m.is_deleted = false OR m.is_deleted IS NULL);

-- Sub-menu yang parent-nya sudah punya module_id, warisi module_id parent-nya
UPDATE menus m SET module_id = (
    SELECT p.module_id FROM menus p WHERE p.id = m.parent_id
) WHERE m.parent_id IS NOT NULL AND m.module_id IS NULL AND (m.is_deleted = false OR m.is_deleted IS NULL);

-- Menu khusus yang namanya tidak persis sama dengan nama module
UPDATE menus SET module_id = (SELECT id FROM modules WHERE name = 'DASHBOARD' LIMIT 1) 
WHERE UPPER(name) IN ('DASHBOARD', 'LANDING') AND module_id IS NULL;

UPDATE menus SET module_id = (SELECT id FROM modules WHERE name = 'MODULES' LIMIT 1)
WHERE UPPER(name) = 'MODULE GROUPS' AND module_id IS NULL;

UPDATE menus SET module_id = (SELECT id FROM modules WHERE name = 'MONITORING' LIMIT 1)
WHERE UPPER(name) = 'SERVER' AND module_id IS NULL;

UPDATE menus SET module_id = (SELECT id FROM modules WHERE name = 'AUDIT-LOGS' LIMIT 1)
WHERE UPPER(name) = 'AUDIT LOGS' AND module_id IS NULL;

-- 3. Hapus tabel roles_menus (otorisasi menu sekarang diturunkan dari role_module_permissions)
DROP TABLE IF EXISTS roles_menus;

-- 4. Hapus kolom module_group_id dari menus (karena ModuleGroup sekarang didapat via Menu -> Module -> ModuleGroup)
ALTER TABLE menus DROP CONSTRAINT IF EXISTS fk_menus_module_group_id;
ALTER TABLE menus DROP COLUMN IF EXISTS module_group_id;

ALTER TABLE IF EXISTS transaction_integrations
    ADD COLUMN IF NOT EXISTS channel character varying(255) DEFAULT 'EMAIL_FORWARD',
    ADD COLUMN IF NOT EXISTS display_name character varying(255),
    ADD COLUMN IF NOT EXISTS verification_url text,
    ADD COLUMN IF NOT EXISTS last_error_message text,
    ADD COLUMN IF NOT EXISTS last_synced_at timestamp(6) without time zone,
    ADD COLUMN IF NOT EXISTS synced_count integer NOT NULL DEFAULT 0;

ALTER TABLE IF EXISTS transaction_integration_logs
    ADD COLUMN IF NOT EXISTS integration_name character varying(255),
    ADD COLUMN IF NOT EXISTS source character varying(255),
    ADD COLUMN IF NOT EXISTS transaction_id integer;

CREATE INDEX IF NOT EXISTS idx_transaction_integrations_user_id
    ON transaction_integrations (user_id)
    WHERE is_deleted = false;

CREATE INDEX IF NOT EXISTS idx_transaction_integration_logs_user_id_id_desc
    ON transaction_integration_logs (user_id, id DESC)
    WHERE is_deleted = false;

INSERT INTO role_module_permissions (id, role_id, module_id, permissions)
SELECT gen_random_uuid(), r.id, m.id, ARRAY['CREATE', 'READ', 'UPDATE', 'DELETE']::character varying(255)[]
FROM roles r
CROSS JOIN modules m
WHERE UPPER(r.name) = 'FINANCIAL'
  AND UPPER(m.name) = 'WEBHOOK'
  AND (r.is_deleted = false OR r.is_deleted IS NULL)
  AND (m.is_deleted = false OR m.is_deleted IS NULL)
  AND NOT EXISTS (
      SELECT 1
      FROM role_module_permissions rmp
      WHERE rmp.role_id = r.id
        AND rmp.module_id = m.id
  );

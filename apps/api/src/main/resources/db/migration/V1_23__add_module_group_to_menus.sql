ALTER TABLE menus ADD COLUMN module_group_id integer;

ALTER TABLE menus
    ADD CONSTRAINT fk_menus_module_group_id FOREIGN KEY (module_group_id)
    REFERENCES module_groups (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION;

ALTER TABLE modules ADD COLUMN parent_id integer;

ALTER TABLE modules
    ADD CONSTRAINT fk_modules_parent_id FOREIGN KEY (parent_id)
    REFERENCES modules (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION;

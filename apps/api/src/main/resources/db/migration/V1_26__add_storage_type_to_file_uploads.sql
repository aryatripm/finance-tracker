ALTER TABLE IF EXISTS file_uploads
    ADD COLUMN IF NOT EXISTS storage_type character varying(32) DEFAULT 'LOCAL' NOT NULL,
    ADD COLUMN IF NOT EXISTS r2_upload_id character varying(255);

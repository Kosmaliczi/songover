ALTER TABLE media.upload
    ADD COLUMN processing_attempts INT NOT NULL DEFAULT 0,
    ADD CONSTRAINT ck_upload_processing_attempts_non_negative CHECK (processing_attempts >= 0);

CREATE TABLE media.processing_job (
    upload_id    UUID                     PRIMARY KEY,
    step         VARCHAR(20)              NOT NULL,
    attempts     INT                      NOT NULL DEFAULT 0,
    available_at TIMESTAMP WITH TIME ZONE NOT NULL,
    duration_ms  INT,
    version      BIGINT                   NOT NULL DEFAULT 0,
    CONSTRAINT fk_processing_job_upload FOREIGN KEY (upload_id) REFERENCES media.upload (id) ON DELETE CASCADE,
    CONSTRAINT ck_processing_job_step CHECK (step IN ('VALIDATE', 'TRANSCODE', 'WAVEFORM')),
    CONSTRAINT ck_processing_job_attempts_non_negative CHECK (attempts >= 0),
    CONSTRAINT ck_processing_job_duration CHECK (step = 'VALIDATE' OR duration_ms > 0)
);

CREATE INDEX idx_processing_job_available_at ON media.processing_job (available_at);

INSERT INTO media.processing_job (upload_id, step, available_at)
SELECT DISTINCT u.id, 'VALIDATE', now()
FROM event_publication e
JOIN media.upload u ON u.id = (e.serialized_event::jsonb ->> 'uploadId')::uuid
WHERE e.event_type = 'io.github.kosmaliczi.songover.media.processing.application.ProcessingRequested'
  AND e.completion_date IS NULL;

DELETE FROM event_publication
WHERE event_type = 'io.github.kosmaliczi.songover.media.processing.application.ProcessingRequested';

ALTER TABLE media.upload DROP COLUMN processing_attempts;

ALTER TABLE catalog.track
    RENAME COLUMN duration_seconds TO duration_ms;

UPDATE catalog.track
SET duration_ms = duration_ms * 1000
WHERE duration_ms IS NOT NULL;

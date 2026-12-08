ALTER TABLE catalog.track
    ADD COLUMN processing_started_at TIMESTAMP WITH TIME ZONE;

-- Tracks already in processing get the migration time as their start, so the stuck processing
-- check treats them like any other track instead of skipping them for lack of a start time.
UPDATE catalog.track
SET processing_started_at = now()
WHERE status = 'PROCESSING';

CREATE INDEX idx_track_processing_started_at ON catalog.track (processing_started_at)
    WHERE status = 'PROCESSING';

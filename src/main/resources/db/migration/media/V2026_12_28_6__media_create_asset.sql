CREATE TABLE media.asset (
    id             UUID                     PRIMARY KEY,
    owner_type     VARCHAR(30)              NOT NULL,
    owner_id       UUID                     NOT NULL,
    storage_prefix VARCHAR(200)             NOT NULL,
    status         VARCHAR(20)              NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    version        BIGINT                   NOT NULL DEFAULT 0,
    CONSTRAINT uk_asset_owner UNIQUE (owner_type, owner_id),
    CONSTRAINT uk_asset_storage_prefix UNIQUE (storage_prefix),
    CONSTRAINT ck_asset_owner_type CHECK (owner_type IN ('CATALOG_TRACK', 'PRIVATE_TRACK')),
    CONSTRAINT ck_asset_status CHECK (status IN ('PENDING', 'PROCESSING', 'READY', 'FAILED'))
);

INSERT INTO media.asset (id, owner_type, owner_id, storage_prefix, status, created_at)
SELECT uuidv7(),
       'CATALOG_TRACK',
       u.track_id,
       'tracks/' || u.track_id || '/',
       CASE
           WHEN t.status IN ('PROCESSING', 'FAILED') THEN t.status
           WHEN t.duration_ms IS NOT NULL THEN 'READY'
           ELSE 'PENDING'
       END,
       u.created_at
FROM (SELECT track_id, min(created_at) AS created_at FROM media.upload GROUP BY track_id) u
LEFT JOIN catalog.track t ON t.id = u.track_id;

ALTER TABLE media.upload ADD COLUMN asset_id UUID;

UPDATE media.upload u
SET asset_id = a.id
FROM media.asset a
WHERE a.owner_id = u.track_id;

ALTER TABLE media.upload
    ALTER COLUMN asset_id SET NOT NULL,
    ADD CONSTRAINT fk_upload_asset FOREIGN KEY (asset_id) REFERENCES media.asset (id),
    DROP COLUMN track_id;

CREATE INDEX idx_upload_asset_id ON media.upload (asset_id);

UPDATE event_publication
SET serialized_event = ((serialized_event::jsonb - 'trackId')
    || jsonb_build_object('ownerType', 'CATALOG_TRACK', 'ownerId', serialized_event::jsonb -> 'trackId'))::text
WHERE event_type IN (
    'io.github.kosmaliczi.songover.media.events.AudioProcessed',
    'io.github.kosmaliczi.songover.media.events.AudioProcessingFailed',
    'io.github.kosmaliczi.songover.media.events.UploadCompleted',
    'io.github.kosmaliczi.songover.media.upload.application.TrackMediaCleanupService$TrackMediaDiscardRequested'
);

UPDATE event_publication
SET event_type  = replace(event_type,
        'media.upload.application.TrackMediaCleanupService$TrackMediaDiscardRequested',
        'media.upload.application.MediaDiscardRequested'),
    listener_id = replace(replace(listener_id,
        'media.upload.application.TrackMediaCleanupService$TrackMediaDiscardRequested',
        'media.upload.application.MediaDiscardRequested'),
        'media.upload.application.TrackMediaCleanupService',
        'media.upload.application.MediaCleanupService')
WHERE listener_id LIKE '%TrackMediaCleanupService%';

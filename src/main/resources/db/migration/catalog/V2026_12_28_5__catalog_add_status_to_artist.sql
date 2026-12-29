ALTER TABLE catalog.artist
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD CONSTRAINT ck_artist_status CHECK (status IN ('ACTIVE', 'INACTIVE'));

ALTER TABLE catalog.artist
    ALTER COLUMN status DROP DEFAULT;

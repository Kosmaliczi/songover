CREATE TABLE media.rendition (
    id           UUID                     PRIMARY KEY,
    asset_id     UUID                     NOT NULL,
    kind         VARCHAR(30)              NOT NULL,
    object_key   VARCHAR(500)             NOT NULL,
    content_type VARCHAR(100)             NOT NULL,
    bitrate_kbps INT,
    size_bytes   BIGINT                   NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    version      BIGINT                   NOT NULL DEFAULT 0,
    CONSTRAINT fk_rendition_asset FOREIGN KEY (asset_id) REFERENCES media.asset (id),
    CONSTRAINT uk_rendition_asset_kind UNIQUE (asset_id, kind),
    CONSTRAINT uk_rendition_object_key UNIQUE (object_key),
    CONSTRAINT ck_rendition_kind CHECK (kind IN ('ORIGINAL', 'STREAM')),
    CONSTRAINT ck_rendition_bitrate_positive CHECK (bitrate_kbps > 0),
    CONSTRAINT ck_rendition_size_positive CHECK (size_bytes > 0)
);

ALTER TABLE media.asset
    ADD COLUMN loudness_lufs  NUMERIC(5, 2),
    ADD COLUMN true_peak_dbtp NUMERIC(5, 2);

ALTER TABLE media.rendition
    DROP CONSTRAINT ck_rendition_kind,
    ADD CONSTRAINT ck_rendition_kind CHECK (kind IN ('ORIGINAL', 'STREAM', 'WAVEFORM'));

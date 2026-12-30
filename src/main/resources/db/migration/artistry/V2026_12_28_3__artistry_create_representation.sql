CREATE TABLE artistry.representation (
    id                    UUID                     PRIMARY KEY,
    artist_id             UUID                     NOT NULL,
    manager_account_id    UUID                     NOT NULL,
    status                VARCHAR(20)              NOT NULL,
    revenue_share_percent NUMERIC(5, 2)            NOT NULL,
    invited_at            TIMESTAMP WITH TIME ZONE NOT NULL,
    started_at            TIMESTAMP WITH TIME ZONE,
    ended_at              TIMESTAMP WITH TIME ZONE,
    version               BIGINT                   NOT NULL DEFAULT 0,
    CONSTRAINT ck_representation_status CHECK (status IN ('PENDING', 'ACTIVE', 'REJECTED', 'ENDED')),
    CONSTRAINT ck_representation_share CHECK (revenue_share_percent BETWEEN 0 AND 100),
    CONSTRAINT ck_representation_active_started CHECK (status <> 'ACTIVE' OR started_at IS NOT NULL),
    CONSTRAINT ck_representation_closed_ended CHECK ((status IN ('REJECTED', 'ENDED')) = (ended_at IS NOT NULL))
);

CREATE UNIQUE INDEX uk_representation_open ON artistry.representation (artist_id, manager_account_id)
    WHERE status IN ('PENDING', 'ACTIVE');
CREATE INDEX idx_representation_manager_account_id ON artistry.representation (manager_account_id);
CREATE INDEX idx_representation_artist_id ON artistry.representation (artist_id);

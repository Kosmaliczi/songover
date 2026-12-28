CREATE SCHEMA IF NOT EXISTS artistry;

CREATE TABLE artistry.artist_member (
    id         UUID                     PRIMARY KEY,
    artist_id  UUID                     NOT NULL,
    account_id UUID                     NOT NULL,
    role       VARCHAR(20)              NOT NULL,
    joined_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_artist_member_artist_account UNIQUE (artist_id, account_id),
    CONSTRAINT ck_artist_member_role CHECK (role IN ('OWNER', 'MEMBER'))
);

CREATE INDEX idx_artist_member_account_id ON artistry.artist_member (account_id);

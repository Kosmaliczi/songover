CREATE SCHEMA IF NOT EXISTS moderation;

CREATE TABLE moderation.audit_log (
    id                     UUID                     PRIMARY KEY,
    actor_account_id       UUID                     NOT NULL,
    on_behalf_of_artist_id UUID                     NOT NULL,
    action                 VARCHAR(50)              NOT NULL,
    target_type            VARCHAR(30)              NOT NULL,
    target_id              UUID                     NOT NULL,
    occurred_at            TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_audit_log_actor ON moderation.audit_log (actor_account_id, occurred_at);
CREATE INDEX idx_audit_log_artist ON moderation.audit_log (on_behalf_of_artist_id, occurred_at);
CREATE INDEX idx_audit_log_target ON moderation.audit_log (target_id);

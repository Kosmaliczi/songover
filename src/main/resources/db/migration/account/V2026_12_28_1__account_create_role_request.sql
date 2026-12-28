CREATE TABLE account.role_request (
    id           UUID                     PRIMARY KEY,
    account_id   UUID                     NOT NULL,
    role         VARCHAR(20)              NOT NULL,
    status       VARCHAR(20)              NOT NULL,
    requested_at TIMESTAMP WITH TIME ZONE NOT NULL,
    decided_at   TIMESTAMP WITH TIME ZONE,
    decided_by   UUID,
    version      BIGINT                   NOT NULL DEFAULT 0,
    CONSTRAINT fk_role_request_account FOREIGN KEY (account_id) REFERENCES account.account (id) ON DELETE CASCADE,
    CONSTRAINT fk_role_request_decided_by FOREIGN KEY (decided_by) REFERENCES account.account (id),
    CONSTRAINT ck_role_request_role CHECK (role IN ('ARTIST', 'MANAGER')),
    CONSTRAINT ck_role_request_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT ck_role_request_decision CHECK (
        (status = 'PENDING' AND decided_at IS NULL AND decided_by IS NULL)
        OR (status <> 'PENDING' AND decided_at IS NOT NULL AND decided_by IS NOT NULL)
    )
);

CREATE UNIQUE INDEX uk_role_request_pending ON account.role_request (account_id, role) WHERE status = 'PENDING';
CREATE INDEX idx_role_request_account_id ON account.role_request (account_id);
CREATE INDEX idx_role_request_status ON account.role_request (status);

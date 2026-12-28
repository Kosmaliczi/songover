CREATE SCHEMA IF NOT EXISTS account;

CREATE TABLE account.account (
    id           UUID                     PRIMARY KEY,
    idp_subject  VARCHAR(255)             NOT NULL,
    display_name VARCHAR(100)             NOT NULL,
    email        VARCHAR(320),
    status       VARCHAR(20)              NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    version      BIGINT                   NOT NULL DEFAULT 0,
    CONSTRAINT uk_account_idp_subject UNIQUE (idp_subject),
    CONSTRAINT ck_account_status CHECK (status IN ('ACTIVE', 'BLOCKED'))
);

CREATE TABLE account.account_role (
    account_id UUID                     NOT NULL,
    role       VARCHAR(20)              NOT NULL,
    granted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    granted_by UUID                     NOT NULL,
    CONSTRAINT pk_account_role PRIMARY KEY (account_id, role),
    CONSTRAINT fk_account_role_account FOREIGN KEY (account_id) REFERENCES account.account (id) ON DELETE CASCADE,
    CONSTRAINT fk_account_role_granted_by FOREIGN KEY (granted_by) REFERENCES account.account (id),
    CONSTRAINT ck_account_role_role CHECK (role IN ('ARTIST', 'MANAGER'))
);

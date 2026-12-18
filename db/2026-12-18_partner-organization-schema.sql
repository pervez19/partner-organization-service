-- partner-organization-service, first release: creates every table of this service.
--
-- Run ONCE (the schema is not auto-updated: spring.jpa.hibernate.ddl-auto = none):
--   createdb -U postgres db-partner-organization
--   psql -U postgres -d db-partner-organization -f 2026-12-18_partner-organization-schema.sql
--
-- Conventions (same as authentication-services):
--   * ids come from <table>_seq, increment 50 (matches allocationSize = 50 in the entities)
--   * created_at / updated_at / deleted_at are epoch milliseconds (BIGINT)
--   * created_by / updated_by / deleted_by hold the user's email (readable on screen);
--     audit_logs also keeps the user id (token claim user_id), which stays correct when an email changes
--   * every business table has account_id: one account never sees another account's rows
--   * partners and projects are soft deleted (is_deleted = true); their codes can then be reused

BEGIN;

-- ============================================================================================
-- partners
-- ============================================================================================
CREATE SEQUENCE partners_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE partners (
    id                 BIGINT PRIMARY KEY,
    uuid               VARCHAR(32)  NOT NULL,
    account_id         VARCHAR(255) NOT NULL,
    organization_name  VARCHAR(150) NOT NULL,
    organization_code  VARCHAR(50)  NOT NULL,
    organization_type  VARCHAR(30)  NOT NULL,
    description        VARCHAR(1000),
    contact_person     VARCHAR(100),
    email              VARCHAR(150),
    phone              VARCHAR(30),
    address            VARCHAR(500),
    country            VARCHAR(100),
    website            VARCHAR(255),
    status             VARCHAR(20)  NOT NULL,
    is_deleted         BOOLEAN      NOT NULL DEFAULT false,
    deleted_by         VARCHAR(255),
    deleted_at         BIGINT,
    version            BIGINT       NOT NULL DEFAULT 0,
    created_by         VARCHAR(255),
    created_at         BIGINT       NOT NULL,
    updated_by         VARCHAR(255),
    updated_at         BIGINT       NOT NULL,
    CONSTRAINT partners_status_check CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
);

-- a code is unique inside an account, ignoring case and deleted partners
CREATE UNIQUE INDEX partners_account_code_key ON partners (account_id, lower(organization_code)) WHERE is_deleted = false;
CREATE INDEX partners_account_status_idx ON partners (account_id, status) WHERE is_deleted = false;
CREATE INDEX partners_account_type_idx ON partners (account_id, organization_type) WHERE is_deleted = false;
CREATE INDEX partners_account_created_idx ON partners (account_id, created_at DESC) WHERE is_deleted = false;

-- ============================================================================================
-- projects
-- ============================================================================================
CREATE SEQUENCE projects_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE projects (
    id              BIGINT PRIMARY KEY,
    uuid            VARCHAR(32)  NOT NULL,
    account_id      VARCHAR(255) NOT NULL,
    project_name    VARCHAR(150) NOT NULL,
    project_code    VARCHAR(50)  NOT NULL,
    description     VARCHAR(1000),
    start_date      DATE         NOT NULL,
    end_date        DATE,
    status          VARCHAR(20)  NOT NULL,
    budget          NUMERIC(19, 2),
    funding_source  VARCHAR(150),
    location        VARCHAR(255),
    is_deleted      BOOLEAN      NOT NULL DEFAULT false,
    deleted_by      VARCHAR(255),
    deleted_at      BIGINT,
    version         BIGINT       NOT NULL DEFAULT 0,
    created_by      VARCHAR(255),
    created_at      BIGINT       NOT NULL,
    updated_by      VARCHAR(255),
    updated_at      BIGINT       NOT NULL,
    CONSTRAINT projects_status_check CHECK (status IN ('PLANNED', 'ONGOING', 'COMPLETED', 'ON_HOLD', 'CANCELLED')),
    CONSTRAINT projects_dates_check CHECK (end_date IS NULL OR end_date >= start_date),
    CONSTRAINT projects_budget_check CHECK (budget IS NULL OR budget >= 0)
);

CREATE UNIQUE INDEX projects_account_code_key ON projects (account_id, lower(project_code)) WHERE is_deleted = false;
CREATE INDEX projects_account_status_idx ON projects (account_id, status) WHERE is_deleted = false;
CREATE INDEX projects_account_start_idx ON projects (account_id, start_date) WHERE is_deleted = false;
CREATE INDEX projects_account_created_idx ON projects (account_id, created_at DESC) WHERE is_deleted = false;

-- ============================================================================================
-- partner_projects: which partner works on which project, and how
-- Removing an assignment sets status = 'REMOVED' (kept as history), so the same pair may be assigned again later.
-- ============================================================================================
CREATE SEQUENCE partner_projects_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE partner_projects (
    id                 BIGINT PRIMARY KEY,
    uuid               VARCHAR(32)  NOT NULL,
    account_id         VARCHAR(255) NOT NULL,
    partner_id         BIGINT       NOT NULL REFERENCES partners (id),
    project_id         BIGINT       NOT NULL REFERENCES projects (id),
    relationship_type  VARCHAR(30)  NOT NULL,
    assigned_date      DATE         NOT NULL,
    remarks            VARCHAR(500),
    status             VARCHAR(20)  NOT NULL,
    created_by         VARCHAR(255),
    created_at         BIGINT       NOT NULL,
    updated_by         VARCHAR(255),
    updated_at         BIGINT       NOT NULL,
    CONSTRAINT partner_projects_status_check CHECK (status IN ('ACTIVE', 'REMOVED')),
    CONSTRAINT partner_projects_type_check CHECK (relationship_type IN
        ('LEAD_PARTNER', 'IMPLEMENTING_PARTNER', 'FUNDING_PARTNER', 'COLLABORATING_PARTNER'))
);

-- only one ACTIVE assignment per partner + project
CREATE UNIQUE INDEX partner_projects_active_key ON partner_projects (partner_id, project_id) WHERE status = 'ACTIVE';
CREATE INDEX partner_projects_project_idx ON partner_projects (project_id, status);
CREATE INDEX partner_projects_account_idx ON partner_projects (account_id, status);

-- ============================================================================================
-- audit_logs: written by the service in the same transaction as the change. There is no API to change them.
-- ============================================================================================
CREATE SEQUENCE audit_logs_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE audit_logs (
    id            BIGINT PRIMARY KEY,
    account_id    VARCHAR(255) NOT NULL,
    entity_type   VARCHAR(30)  NOT NULL,
    entity_id     BIGINT       NOT NULL,
    action        VARCHAR(20)  NOT NULL,
    old_values    TEXT,          -- JSON of the record before the change
    new_values    TEXT,          -- JSON of the record after the change
    performed_by_id BIGINT     NOT NULL,      -- user id from the token (users.id in db-acl)
    performed_by  VARCHAR(255),               -- the user's email at the time of the change
    performed_at  BIGINT       NOT NULL
);

CREATE INDEX audit_logs_account_time_idx ON audit_logs (account_id, performed_at DESC);
CREATE INDEX audit_logs_entity_idx ON audit_logs (account_id, entity_type, entity_id);
CREATE INDEX audit_logs_user_idx ON audit_logs (account_id, performed_by_id);

COMMIT;

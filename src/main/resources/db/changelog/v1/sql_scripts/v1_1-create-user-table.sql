CREATE TABLE users (
    id                UUID         NOT NULL,
    username          varchar(64)  NOT NULL,
    password          varchar(128) NOT NULL,
    enabled           boolean      NOT NULL,
    email             varchar(254) NOT NULL,
    role              VARCHAR(20)  NOT NULL,
    created_at        timestamptz  NOT NULL,
    updated_at        timestamptz  NOT NULL,
    last_login_at     timestamptz,
    CONSTRAINT pk_users_id         PRIMARY KEY (id),
    CONSTRAINT uk_users_username   UNIQUE (username),
    CONSTRAINT uk_users_email      UNIQUE (email),
    CONSTRAINT chk_users_role      CHECK (role IN ('ADMIN', 'USER'))
);
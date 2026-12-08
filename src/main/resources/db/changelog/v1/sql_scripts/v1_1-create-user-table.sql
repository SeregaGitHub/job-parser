CREATE TABLE IF NOT EXISTS users (
    id                UUID         NOT NULL,
    username          varchar(64)  NOT NULL,
    password          varchar(128) NOT NULL,
    enabled           boolean      NOT NULL,
    email             varchar(128) NOT NULL,
    role              user_role    NOT NULL,
    created_at        timestamp    NOT NULL,
    updated_at        timestamp    NOT NULL,
    last_login_at     timestamp    NOT NULL,
    CONSTRAINT pk_users_id         PRIMARY KEY (id),
    CONSTRAINT uk_users_username   UNIQUE (username),
    CONSTRAINT uk_users_email      UNIQUE (email)
);
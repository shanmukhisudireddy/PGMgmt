
-- Roles table
CREATE TABLE roles (
    role_id BIGINT NOT NULL AUTO_INCREMENT,
    role_name VARCHAR(255) NOT NULL,

    CONSTRAINT pk_roles PRIMARY KEY (role_id),
    CONSTRAINT uk_role_name UNIQUE (role_name)
);

-- Permissions table
CREATE TABLE permissions (
    permission_id BIGINT NOT NULL AUTO_INCREMENT,
    permission_name VARCHAR(255) NOT NULL,

    CONSTRAINT pk_permissions PRIMARY KEY (permission_id),
    CONSTRAINT uk_permission_name UNIQUE (permission_name)
);

-- Users table
CREATE TABLE users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(255) NOT NULL,
    emailid VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    account_status VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    username VARCHAR(8) NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (user_id),
    CONSTRAINT uk_emailid UNIQUE (emailid),
    CONSTRAINT uk_username UNIQUE (username)
);

-- User and Role relationship
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,

    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
        REFERENCES users (user_id),

    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id)
        REFERENCES roles (role_id),

    CONSTRAINT uk_user_role
        UNIQUE (user_id, role_id)
);

-- Role and Permission relationship
CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,

    CONSTRAINT fk_role_permissions_role
        FOREIGN KEY (role_id)
        REFERENCES roles (role_id),

    CONSTRAINT fk_role_permissions_permission
        FOREIGN KEY (permission_id)
        REFERENCES permissions (permission_id),

    CONSTRAINT uk_role_permission
        UNIQUE (role_id, permission_id)
);

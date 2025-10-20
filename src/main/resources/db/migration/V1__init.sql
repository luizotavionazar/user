-- Schema + Seed inicial
-- USERS
CREATE TABLE IF NOT EXISTS users (
  id BINARY(16) NOT NULL,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  active BIT(1) NOT NULL DEFAULT b'1',
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  CONSTRAINT pk_users PRIMARY KEY (id),
  CONSTRAINT uq_users_email UNIQUE (email)
) ENGINE=InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- USER_ROLES
CREATE TABLE IF NOT EXISTS user_roles (
  user_id BINARY(16) NOT NULL,
  role VARCHAR(50) NOT NULL,
  CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT uq_user_roles UNIQUE (user_id, role),
  INDEX ix_user_roles_user (user_id),
  INDEX ix_user_roles_role (role)
) ENGINE=InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- Seed: admin (UUID fixo) + roles
-- Dica: troque o UUID e o hash antes de produção
SET @ADMIN_ID = UNHEX(REPLACE('11111111-1111-1111-1111-111111111111','-',''));

INSERT INTO users (id, name, email, password_hash, active, created_at, updated_at)
VALUES (
  @ADMIN_ID,
  'Admin',
  'luizzotavionazar@outlook.com',
  '$2a$10$5Qd0keQbP1g7q5mQvtH6hOS5s8m8t8n0aRj2r3z2v6yG9g7rWwCkK', -- senha: admin123
  b'1',
  CURRENT_TIMESTAMP(6),
  CURRENT_TIMESTAMP(6)
)
ON DUPLICATE KEY UPDATE email = email;

INSERT INTO user_roles (user_id, role) VALUES
  (@ADMIN_ID, 'ADMIN'),
  (@ADMIN_ID, 'USER')
ON DUPLICATE KEY UPDATE role = VALUES(role);

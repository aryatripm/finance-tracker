-- Flyway migration: add api_keys table

CREATE TABLE api_keys (
  id SERIAL PRIMARY KEY,
  api_key VARCHAR(255) NOT NULL UNIQUE,
  name VARCHAR(255),
  revoked BOOLEAN DEFAULT FALSE,
  user_id UUID,
  created_by VARCHAR(255),
  creation_date TIMESTAMP,
  last_modified_by VARCHAR(255),
  last_modified_date TIMESTAMP,
  is_deleted BOOLEAN DEFAULT FALSE,
  deleted_date TIMESTAMP,
  CONSTRAINT fk_api_keys_user FOREIGN KEY (user_id) REFERENCES users(id)
);


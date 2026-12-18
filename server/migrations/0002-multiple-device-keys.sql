-- Preserve multiple SE sessions for the same Minecraft account (for example, two PCs).
-- Apply this migration to an existing D1 database before deploying the matching Worker.
CREATE TABLE IF NOT EXISTS user_keys (
  key_hash TEXT PRIMARY KEY,
  uuid TEXT NOT NULL,
  created INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS user_keys_uuid_created ON user_keys (uuid, created DESC);

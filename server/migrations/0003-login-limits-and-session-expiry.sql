-- Add expiry and revocation identity to every SE login key, and durable login-start rate limits.
ALTER TABLE user_keys ADD COLUMN key_id TEXT;
ALTER TABLE user_keys ADD COLUMN expires_at INTEGER;

-- Existing multi-device keys receive a stable revocation ID and a 180-day lifetime.
UPDATE user_keys
SET key_id = lower(hex(randomblob(16))),
    expires_at = created + 15552000000
WHERE key_id IS NULL OR expires_at IS NULL;

-- Preserve the last single-device key for each account during the transition.
INSERT OR IGNORE INTO user_keys (key_hash, uuid, created, key_id, expires_at)
SELECT key_hash, uuid,
       CAST(strftime('%s', 'now') AS INTEGER) * 1000,
       lower(hex(randomblob(16))),
       CAST(strftime('%s', 'now') AS INTEGER) * 1000 + 15552000000
FROM users;

CREATE UNIQUE INDEX IF NOT EXISTS user_keys_key_id ON user_keys (key_id);
CREATE INDEX IF NOT EXISTS user_keys_uuid_expiry ON user_keys (uuid, expires_at);

-- Fixed one-minute buckets; keys are hashed IP identifiers, not raw IP addresses.
CREATE TABLE IF NOT EXISTS login_limits (
  bucket TEXT NOT NULL,
  window INTEGER NOT NULL,
  hits INTEGER NOT NULL,
  PRIMARY KEY (bucket, window)
);

CREATE TABLE IF NOT EXISTS revoked_keys (
  key_hash TEXT PRIMARY KEY,
  uuid TEXT NOT NULL,
  expires_at INTEGER NOT NULL,
  revoked_at INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS revoked_keys_expiry ON revoked_keys (expires_at);

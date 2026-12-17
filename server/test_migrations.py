import sqlite3
import time
from pathlib import Path

ROOT = Path(__file__).parent
db = sqlite3.connect(":memory:")

db.executescript("""
CREATE TABLE users (
    uuid TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    key_hash TEXT NOT NULL
);
""")
db.executescript((ROOT / "migrations" / "0002-multiple-device-keys.sql").read_text())

now = int(time.time() * 1000)
db.executemany(
    "INSERT INTO users (uuid, name, key_hash) VALUES (?, ?, ?)",
    [
        ("account-a", "PlayerA", "legacy-key-a"),
        ("account-b", "PlayerB", "existing-key-b"),
    ],
)
db.executemany(
    "INSERT INTO user_keys (key_hash, uuid, created) VALUES (?, ?, ?)",
    [
        ("device-key-a1", "account-a", now - 1000),
        ("device-key-a2", "account-a", now - 2000),
        # This account's legacy key is already in user_keys; migration must not duplicate it.
        ("existing-key-b", "account-b", now - 3000),
    ],
)

db.executescript((ROOT / "migrations" / "0003-login-limits-and-session-expiry.sql").read_text())

rows = db.execute(
    "SELECT key_hash, uuid, created, key_id, expires_at FROM user_keys"
).fetchall()
assert len(rows) == 4, f"Expected 3 preserved keys plus 1 legacy key, got {len(rows)}"
assert len({row[3] for row in rows}) == len(rows), "Session IDs must be unique"
assert all(row[3] and row[4] for row in rows), "Every migrated key needs an ID and expiry"

by_hash = {row[0]: row for row in rows}
for key_hash in ("device-key-a1", "device-key-a2", "existing-key-b"):
    row = by_hash[key_hash]
    assert row[4] == row[2] + 15_552_000_000, f"Incorrect expiry backfill for {key_hash}"

legacy = by_hash["legacy-key-a"]
assert legacy[1] == "account-a"
assert legacy[4] > now
assert db.execute("SELECT COUNT(*) FROM login_limits").fetchone()[0] == 0
assert db.execute("SELECT COUNT(*) FROM revoked_keys").fetchone()[0] == 0

# The eight-session retention query must keep the just-issued key even when
# several logins share the same millisecond timestamp.
db.execute("INSERT INTO users (uuid, name, key_hash) VALUES (?, ?, ?)", ("account-c", "PlayerC", "old-0"))
for index in range(8):
    db.execute(
        "INSERT INTO user_keys (key_hash, uuid, created, key_id, expires_at) VALUES (?, ?, ?, ?, ?)",
        (f"old-{index}", "account-c", now, f"old-id-{index}", now + 15_552_000_000),
    )
db.execute(
    "INSERT INTO user_keys (key_hash, uuid, created, key_id, expires_at) VALUES (?, ?, ?, ?, ?)",
    ("new-key", "account-c", now, "new-session-id", now + 15_552_000_000),
)
db.execute(
    "DELETE FROM user_keys WHERE uuid = ? AND key_hash != ? AND key_hash NOT IN "
    "(SELECT key_hash FROM user_keys WHERE uuid = ? AND key_hash != ? "
    "ORDER BY created DESC, key_hash DESC LIMIT 7)",
    ("account-c", "new-key", "account-c", "new-key"),
)
retained = {
    row[0] for row in db.execute(
        "SELECT key_hash FROM user_keys WHERE uuid = ?", ("account-c",)
    )
}
assert len(retained) == 8
assert "new-key" in retained

# Fresh installs use schema.sql rather than applying incremental migrations.
fresh = sqlite3.connect(":memory:")
fresh.executescript((ROOT / "schema.sql").read_text())
tables = {
    row[0] for row in fresh.execute(
        "SELECT name FROM sqlite_master WHERE type = 'table'"
    )
}
assert {"users", "user_keys", "login_limits", "revoked_keys", "saves"} <= tables

print("D1 migration smoke tests passed")

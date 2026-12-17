const json = (d, s = 200) => Response.json(d, { status: s });
const fail = (code, msg, extra = {}) => json({ Success: false, success: false, Code: code, Error: msg, error: { code, message: msg }, ...extra });
const methodNotAllowed = (allow) => new Response(JSON.stringify({ Success: false, Error: "Method not allowed" }), {
  status: 405, headers: { "Content-Type": "application/json; charset=utf-8", Allow: allow },
});
const hex = (n) => [...crypto.getRandomValues(new Uint8Array(n))].map((b) => b.toString(16).padStart(2, "0")).join("");
const sha = async (s) => [...new Uint8Array(await crypto.subtle.digest("SHA-256", new TextEncoder().encode(s)))].map((b) => b.toString(16).padStart(2, "0")).join("");
const MAX_BYTES = 1900000;
const MAX_AUTH_BODY_BYTES = 32768;
const OWNER_UUID = "a42390d29c3349c091cefebb88926859";
const SUPPORTER_UUIDS = new Set(["ad14e7f9266f4a47bd6972c2dc7d7784"]);
const isSupporter = (uuid) => SUPPORTER_UUIDS.has(String(uuid).replaceAll("-", "").toLowerCase());
const SYMBOLS = ["★", "☆", "✦", "❤", "✿", "☘", "⚔", "♛", "♔", "♕", "♖", "♗", "♘", "♙", "♚", "♜", "♝", "♞", "♟", "◆", "◇", "◈", "❖", "●", "○", "■", "□", "▲", "△", "▼", "▽", "➤", "➜", "»", "›", "✧", "❀", "❄", "☀"];
const stripCodes = (s) => s.replace(/&#[0-9a-fA-F]{6}|&[0-9a-fk-or]/g, "");

const DEFAULTS = {
  enabled: true, stat: "none", color: "#FFFFFF", colorName: true, colorLevel: false, teamTag: false, teamTagIn: [],
  in: { logo: [], name: ["head", "tab", "chat"], level: [], rank: [], stat: [] },
  colors: { name: { color: "#FFFFFF" } },
};

const isOwner = (uuid) => String(uuid).replaceAll("-", "").toLowerCase() === OWNER_UUID;
const entry = (uuid, name, s) => ({ uuid, name, rank: isOwner(uuid) ? "owner" : isSupporter(uuid) ? "supporter" : "user", color: s.color, to: s.colorTo ?? null, in: { ...(s.in || {}), logo: [] }, colors: s.colors, look: isOwner(uuid) ? { ...(s.look || {}), before: s.ownerIcon || "♛" } : s.look, nick: s.nick || null });

async function own(env, user) {
  const row = await env.DB.prepare("SELECT settings FROM customizers WHERE uuid = ?").bind(user.uuid).first();
  const owner = isOwner(user.uuid);
  const supporter = owner || isSupporter(user.uuid);
  const settings = row ? JSON.parse(row.settings) : owner ? {
    ...DEFAULTS, teamTag: true, teamTagIn: ["head", "tab", "chat"],
    in: { ...DEFAULTS.in, tag: ["head", "tab", "chat"] },
    colors: { ...DEFAULTS.colors, tag: { color: "#55FFFF" } },
  } : DEFAULTS;
  return {
    Success: true, rank: owner ? "owner" : supporter ? "supporter" : "user", supporter, rankInfo: { label: owner ? (settings.ownerLabel || "OWNER") : supporter ? "SUPPORTER" : "SE", tag: owner ? (settings.ownerLabel || "OWNER") : null, color: owner ? (settings.ownerColor || "#FFD54A") : "#55FFFF" }, settings, preview: entry(user.uuid, user.name, settings),
    values: {}, stats: [{ id: "none", label: "None" }], gradient: true, gradientColors: 3, team: owner,
    symbols: SYMBOLS, sizes: { min: 0.25, max: 1, step: 0.05 },
  };
}

const b64 = (s) => Uint8Array.from(atob(s), (c) => c.charCodeAt(0));
const rsa = async (spki, hash, sig, data) => crypto.subtle.verify("RSASSA-PKCS1-v1_5", await crypto.subtle.importKey("spki", b64(spki), { name: "RSASSA-PKCS1-v1_5", hash }, false, ["verify"]), b64(sig), data);
const anyKey = async (list, sig, data) => { for (const k of list) if (await rsa(k.publicKey, "SHA-1", sig, data)) return true; return false; };

async function mojangKeys(env) {
  const row = await env.DB.prepare("SELECT body, fetched FROM mojang_keys WHERE id = 1").first();
  if (row && Date.now() - row.fetched < 86400000) return { keys: JSON.parse(row.body), source: "stored" };
  let status = "unreachable";
  try {
    const r = await fetch("https://api.minecraftservices.com/publickeys");
    status = r.status;
    if (r.status === 200) {
      const body = await r.text(), keys = JSON.parse(body);
      await env.DB.prepare("INSERT INTO mojang_keys (id, body, fetched) VALUES (1, ?, ?) ON CONFLICT(id) DO UPDATE SET body = excluded.body, fetched = excluded.fetched").bind(body, Date.now()).run();
      return { keys, source: "fetched" };
    }
  } catch {}
  return row ? { keys: JSON.parse(row.body), source: "stored" } : { keys: null, source: "missing " + status };
}

/** Proves the account with Mojang's signatures, without calling Mojang for this player. */
async function verify(env, b) {
  // Bound attacker-controlled base64 before decoding or doing signature work.
  if (!b || typeof b.profileValue !== "string" || b.profileValue.length > 16384 ||
      typeof b.profileSignature !== "string" || b.profileSignature.length > 4096) return null;
  const { keys } = await mojangKeys(env);
  if (!keys) return null;
  if (!(await anyKey(keys.profilePropertyKeys, b.profileSignature, new TextEncoder().encode(b.profileValue)))) return null;
  const profile = JSON.parse(new TextDecoder().decode(b64(b.profileValue)));
  const now = Date.now();
  if (
    !/^[a-f0-9]{32}$/i.test(profile.profileId || "") ||
    !/^[A-Za-z0-9_]{1,16}$/.test(profile.profileName || "") ||
    !Number.isSafeInteger(profile.timestamp) ||
    Math.abs(now - profile.timestamp) > 86400000 ||
    !Number.isSafeInteger(b.expiresAt) ||
    b.expiresAt <= now ||
    typeof b.serverId !== "string" || !/^se-[a-f0-9]{32}$/.test(b.serverId) ||
    typeof b.profileValue !== "string" || b.profileValue.length > 16384 ||
    typeof b.profileSignature !== "string" || b.profileSignature.length > 4096 ||
    typeof b.publicKey !== "string" || b.publicKey.length > 2048 ||
    typeof b.keySignature !== "string" || b.keySignature.length > 4096 ||
    typeof b.proof !== "string" || b.proof.length > 4096
  ) return null;
  const pub = b64(b.publicKey);
  if (pub.length < 128 || pub.length > 1024) return null;
  const payload = new Uint8Array(24 + pub.length);
  payload.set(profile.profileId.match(/../g).map((h) => parseInt(h, 16)), 0);
  new DataView(payload.buffer).setBigInt64(16, BigInt(b.expiresAt));
  payload.set(pub, 24);
  if (!(await anyKey(keys.playerCertificateKeys, b.keySignature, payload))) return null;
  if (!(await rsa(b.publicKey, "SHA-256", b.proof, new TextEncoder().encode(b.serverId)))) return null;
  return { id: profile.profileId, name: profile.profileName };
}

async function handle(request, env) {
  const url = new URL(request.url), path = url.pathname, post = request.method === "POST";

  if (path === "/health") {
    if (request.method !== "GET") return methodNotAllowed("GET");
    return json({ ok: true, mojangKeys: (await mojangKeys(env)).source });
  }
  if (path === "/auth/mojang/start") {
    if (!post) return methodNotAllowed("POST");
    const serverId = "se-" + hex(16);
    await env.DB.batch([
      env.DB.prepare("DELETE FROM logins WHERE created < ?").bind(Date.now() - 120000),
      env.DB.prepare("INSERT INTO logins (server_id, created) VALUES (?, ?)").bind(serverId, Date.now()),
    ]);
    return json({ success: true, data: { serverId } });
  }
  if (path === "/auth/mojang/finish") {
    if (!post) return methodNotAllowed("POST");
    const declaredLength = Number(request.headers.get("content-length") || 0);
    if (declaredLength > MAX_AUTH_BODY_BYTES) return fail("TOO_LARGE", "Login proof is too large");
    const raw = await request.text();
    if (new TextEncoder().encode(raw).length > MAX_AUTH_BODY_BYTES) return fail("TOO_LARGE", "Login proof is too large");
    let body;
    try { body = JSON.parse(raw || "{}"); } catch { return fail("BAD_REQUEST", "Bad login proof"); }
    if (!body || typeof body !== "object" || Array.isArray(body)) return fail("BAD_REQUEST", "Bad login proof");
    const { serverId } = body;
    if (typeof serverId !== "string") return fail("BAD_REQUEST", "Bad request");
    const used = await env.DB.prepare("DELETE FROM logins WHERE server_id = ? AND created > ?").bind(serverId, Date.now() - 120000).run();
    if (!used.meta.changes) return fail("LOGIN_EXPIRED", "Login expired, try again");
    const profile = await verify(env, body).catch(() => null);
    if (!profile) return fail("NOT_VERIFIED", "Could not verify your Minecraft account");
    const key = hex(32);
    const keyHash = await sha(key);
    // One Minecraft account can be signed in on several PCs. Keep a small set of
    // independent keys instead of invalidating every other installation on login.
    await env.DB.batch([
      // Upgrade the previous single-key record before replacing it, so an already
      // signed-in installation remains valid after the first multi-device login.
      env.DB.prepare("INSERT INTO user_keys (key_hash, uuid, created) SELECT key_hash, uuid, ? FROM users WHERE uuid = ? ON CONFLICT(key_hash) DO NOTHING")
        .bind(Date.now(), profile.id),
      env.DB.prepare("INSERT INTO users (uuid, name, key_hash) VALUES (?, ?, ?) ON CONFLICT(uuid) DO UPDATE SET name = excluded.name, key_hash = excluded.key_hash")
        .bind(profile.id, profile.name, keyHash),
      env.DB.prepare("INSERT INTO user_keys (key_hash, uuid, created) VALUES (?, ?, ?) ON CONFLICT(key_hash) DO UPDATE SET uuid = excluded.uuid, created = excluded.created")
        .bind(keyHash, profile.id, Date.now()),
      env.DB.prepare("DELETE FROM user_keys WHERE uuid = ? AND key_hash NOT IN (SELECT key_hash FROM user_keys WHERE uuid = ? ORDER BY created DESC, key_hash DESC LIMIT 8)")
        .bind(profile.id, profile.id),
    ]);
    return json({ success: true, data: { key, uuid: profile.id } });
  }

  // Public list everyone's mod reads
  if (path === "/badges") {
    if (request.method !== "GET") return methodNotAllowed("GET");
    // A global revision must change when any player's settings change, not only when the newest row changes.
    const v = await env.DB.prepare("SELECT COUNT(*) AS n, CAST(COALESCE(SUM(updated), 0) AS TEXT) AS revision FROM customizers").first();
    const version = v.n + "-" + v.revision;
    if (url.searchParams.get("v") === version) return json({ Success: true, version, unchanged: true });
    const { results } = await env.DB.prepare("SELECT c.uuid, u.name, c.settings FROM customizers c JOIN users u ON u.uuid = c.uuid ORDER BY c.updated DESC LIMIT 2000").all();
    const owner = results.find((r) => isOwner(r.uuid));
    const ownerSettings = owner ? JSON.parse(owner.settings) : {};
    const ownerLabel = ownerSettings.ownerLabel || "OWNER", ownerColor = ownerSettings.ownerColor || "#FFD54A";
    const team = owner ? [{ uuid: owner.uuid, name: owner.name, rank: "owner", tagIn: ["head", "tab", "chat"] }] : [];
    return json({ Success: true, version, badges: results.map((r) => entry(r.uuid, r.name, JSON.parse(r.settings))), team, ranks: { ...(owner ? { owner: { label: ownerLabel, tag: ownerLabel, color: ownerColor } } : {}), ...(results.some((r) => isSupporter(r.uuid)) ? { supporter: { label: "SUPPORTER", tag: null, color: "#55FFFF" } } : {}) } });
  }

  const key = request.headers.get("x-se-key");
  const keyHash = key && await sha(key);
  // The users.key_hash lookup retains compatibility with keys issued before
  // multi-device support; user_keys holds the additional active installations.
  const user = keyHash && await env.DB.prepare(
    "SELECT uuid, name FROM users WHERE key_hash = ? " +
    "UNION SELECT u.uuid, u.name FROM user_keys k JOIN users u ON u.uuid = k.uuid WHERE k.key_hash = ? LIMIT 1"
  ).bind(keyHash, keyHash).first();
  if (!user) return fail("INVALID_KEY", "Not signed in");

  if (path === "/badge") {
    if (request.method !== "GET" && !post) return methodNotAllowed("GET, POST");
    if (!post) return json(await own(env, user));
    const text = await request.text();
    if (new TextEncoder().encode(text).length > 8000) return fail("TOO_LARGE", "Settings are too large");
    let s; try { s = JSON.parse(text); } catch { return fail("BAD_REQUEST", "Bad request"); }
    if (!s || typeof s !== "object" || Array.isArray(s) || typeof s.color !== "string" || typeof s.stat !== "string") {
      return fail("BAD_REQUEST", "Bad request");
    }
    if (isOwner(user.uuid)) {
      s.ownerLabel = String(s.ownerLabel || "OWNER").replace(/[^A-Za-z0-9_]/g, "").slice(0, 16) || "OWNER";
      if (!/^#[0-9a-fA-F]{6}$/.test(s.ownerColor || "")) s.ownerColor = "#FFD54A";
      if (!SYMBOLS.includes(s.ownerIcon)) s.ownerIcon = "♛";
    } else {
      delete s.ownerLabel; delete s.ownerColor; delete s.ownerIcon;
    }
    if (s.nick != null) {
      const plain = stripCodes(String(s.nick)).trim();
      if (String(s.nick).length > 100 || !/^[A-Za-z0-9 _.\-★☆✦❤]{1,24}$/.test(plain)) return fail("BAD_NAME", "Use 1-24 letters, numbers, spaces or _ . -");
      const taken = await env.DB.prepare("SELECT 1 FROM users WHERE lower(name) = lower(?) AND uuid != ?").bind(plain, user.uuid).first();
      if (taken) return fail("BAD_NAME", "That is another player's name");
    }
    await env.DB.prepare("INSERT INTO customizers (uuid, settings, updated) VALUES (?, ?, ?) ON CONFLICT(uuid) DO UPDATE SET settings = excluded.settings, updated = MAX(excluded.updated, customizers.updated + 1)")
      .bind(user.uuid, JSON.stringify(s), Date.now()).run();
    return json(await own(env, user));
  }

  if (path === "/cloudSync") {
    if (request.method !== "GET") return methodNotAllowed("GET");
    const { results } = await env.DB.prepare("SELECT slot, version, size, updated AS updatedAt FROM saves WHERE uuid = ?").bind(user.uuid).all();
    return json({ Success: true, slots: results });
  }
  const m = path.match(/^\/cloudSync\/([a-z0-9]{1,16})(\/delete)?$/);
  if (!m) return json({ Success: false, Error: "Not found" }, 404);
  const [, slot, del] = m;
  if (del && !post) return methodNotAllowed("POST");
  if (!del && request.method !== "GET" && !post) return methodNotAllowed("GET, POST");
  if (del && post) {
    await env.DB.prepare("DELETE FROM saves WHERE uuid = ? AND slot = ?").bind(user.uuid, slot).run();
    return json({ Success: true });
  }
  const row = await env.DB.prepare("SELECT data, version, updated FROM saves WHERE uuid = ? AND slot = ?").bind(user.uuid, slot).first();
  if (!post) return row ? json({ Success: true, data: row.data, version: row.version, updatedAt: row.updated }) : fail("NO_SAVE", "No cloud save yet");

  const body = await request.json().catch(() => null);
  if (!body || typeof body.data !== "string") return fail("BAD_REQUEST", "Bad request");
  const baseVersion = body.baseVersion ?? 0;
  if (!Number.isSafeInteger(baseVersion) || baseVersion < 0 || (body.force !== undefined && typeof body.force !== "boolean")) {
    return fail("BAD_REQUEST", "Bad request");
  }
  const force = body.force === true;
  const size = new TextEncoder().encode(body.data).length;
  if (size > MAX_BYTES) return fail("TOO_LARGE", "Your save is too large for Cloud Sync");

  // Compare-and-swap in one SQLite statement: two clients cannot both overwrite the same base version.
  const saved = await env.DB.prepare(
    "INSERT INTO saves (uuid, slot, data, version, size, updated) " +
    "SELECT ?, ?, ?, 1, ?, ? WHERE ? = 0 OR ? = 1 OR EXISTS (SELECT 1 FROM saves WHERE uuid = ? AND slot = ?) " +
    "ON CONFLICT(uuid, slot) DO UPDATE SET data = excluded.data, version = saves.version + 1, size = excluded.size, updated = excluded.updated " +
    "WHERE ? = 1 OR saves.version = ? RETURNING version"
  ).bind(user.uuid, slot, body.data, size, Date.now(), baseVersion, force ? 1 : 0, user.uuid, slot, force ? 1 : 0, baseVersion).first();

  if (!saved) {
    const latest = await env.DB.prepare("SELECT version FROM saves WHERE uuid = ? AND slot = ?").bind(user.uuid, slot).first();
    const version = latest?.version ?? 0;
    return fail("CONFLICT", "The cloud save changed", { Conflict: true, version });
  }
  return json({ Success: true, version: saved.version });
}

export default {
  async fetch(request, env) {
    try { return await handle(request, env); }
    catch (e) { console.error(e); return json({ Success: false, Error: "Server error" }, 500); }
  },
};

const json = (d, s = 200) => Response.json(d, { status: s });
const fail = (code, msg, extra = {}) => json({ Success: false, success: false, Code: code, Error: msg, error: { code, message: msg }, ...extra });
const methodNotAllowed = (allow) => new Response(JSON.stringify({ Success: false, Error: "Method not allowed" }), {
  status: 405, headers: { "Content-Type": "application/json; charset=utf-8", Allow: allow },
});
const hex = (n) => [...crypto.getRandomValues(new Uint8Array(n))].map((b) => b.toString(16).padStart(2, "0")).join("");
const sha = async (s) => [...new Uint8Array(await crypto.subtle.digest("SHA-256", new TextEncoder().encode(s)))].map((b) => b.toString(16).padStart(2, "0")).join("");
const MAX_BYTES = 1900000;
const MAX_AUTH_BODY_BYTES = 32768;
const MAX_CLOUD_BODY_BYTES = MAX_BYTES * 3 + 65536;
const SESSION_TTL_MS = 180 * 24 * 60 * 60 * 1000;

export async function readBoundedBody(request, maxBytes) {
  const declared = Number(request.headers.get("content-length") || 0);
  if (Number.isFinite(declared) && declared > maxBytes) {
    await request.body?.cancel();
    return { tooLarge: true, text: "" };
  }
  if (!request.body) return { tooLarge: false, text: "" };
  const reader = request.body.getReader();
  const chunks = [];
  let total = 0;
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      total += value.byteLength;
      if (total > maxBytes) {
        await reader.cancel();
        return { tooLarge: true, text: "" };
      }
      chunks.push(value);
    }
  } finally {
    reader.releaseLock();
  }
  const bytes = new Uint8Array(total);
  let offset = 0;
  for (const chunk of chunks) {
    bytes.set(chunk, offset);
    offset += chunk.byteLength;
  }
  return { tooLarge: false, text: new TextDecoder().decode(bytes) };
}

const tooManyLogins = () => new Response(JSON.stringify({
  Success: false, success: false, Code: "RATE_LIMITED", Error: "Too many login attempts. Please wait a minute.",
  error: { code: "RATE_LIMITED", message: "Too many login attempts. Please wait a minute." },
}), { status: 429, headers: { "Content-Type": "application/json; charset=utf-8", "Retry-After": "60" } });
const OWNER_UUID = "a42390d29c3349c091cefebb88926859";
const SUPPORTER_UUIDS = new Set(["ad14e7f9266f4a47bd6972c2dc7d7784"]);
const isSupporter = (uuid) => SUPPORTER_UUIDS.has(String(uuid).replaceAll("-", "").toLowerCase());
// This fingerprint changes automatically when the owner or supporter allowlist changes.
const SUPPORTER_REVISION = [...SUPPORTER_UUIDS].sort().join(",") + ":" + OWNER_UUID;

export async function takeLoginLimit(env, bucket, window, limit) {
  const row = await env.DB.prepare(
    "INSERT INTO login_limits (bucket, window, hits) VALUES (?, ?, 1) " +
    "ON CONFLICT(bucket, window) DO UPDATE SET hits = login_limits.hits + 1 RETURNING hits"
  ).bind(bucket, window).first();
  return (row?.hits ?? limit + 1) <= limit;
}
const SYMBOLS = ["★", "☆", "✦", "❤", "✿", "☘", "⚔", "♛", "♔", "♕", "♖", "♗", "♘", "♙", "♚", "♜", "♝", "♞", "♟", "◆", "◇", "◈", "❖", "●", "○", "■", "□", "▲", "△", "▼", "▽", "➤", "➜", "»", "›", "✧", "❀", "❄", "☀"];
const stripCodes = (s) => s.replace(/&#[0-9a-fA-F]{6}|&[0-9a-fk-or]/g, "");

const PLACES = new Set(["head", "tab", "chat"]);
const PARTS = new Set(["stat", "name", "level", "tag", "rank"]);
const EFFECTS = new Set(["static", "wave", "pulse", "chroma", "shine", "flash", "sparkle"]);
const MOTIONS = new Set(["none", "wavy", "bounce", "shake", "glitch"]);
const HEX_COLOR = /^#[0-9a-fA-F]{6}$/;
const COLOR_FIELDS = new Set([
  "color", "to", "mid", "open", "close", "plus", "effect", "chain", "motion",
  "hypixel", "hypixelBrackets", "hypixelPlus", "bold", "italic", "underline",
  "strike", "before", "after",
]);
const SETTING_FIELDS = new Set([
  "enabled", "stat", "color", "colorTo", "colorName", "colorLevel", "teamTag",
  "teamTagIn", "in", "colors", "look", "nick", "ownerLabel", "ownerColor", "ownerIcon",
]);
const isRecord = (v) => v !== null && typeof v === "object" && !Array.isArray(v);
const validHex = (v) => typeof v === "string" && HEX_COLOR.test(v);
const validSymbol = (v) => v == null || SYMBOLS.includes(v);
const validPlaces = (v, statOnlyHead = false) =>
  Array.isArray(v) && v.length <= 3 && new Set(v).size === v.length &&
  v.every((p) => PLACES.has(p) && (!statOnlyHead || p === "head"));

function normalizePartColor(value, part) {
  if (!isRecord(value) || !validHex(value.color)) return null;
  const out = { color: value.color };
  for (const key of Object.keys(value)) {
    if (!COLOR_FIELDS.has(key)) continue;
    const v = value[key];
    if (key === "color") continue;
    if (["to", "open", "close", "plus"].includes(key)) {
      if (v != null && !validHex(v)) return null;
      if (v != null) out[key] = v;
    } else if (key === "mid") {
      if (v != null && (!Array.isArray(v) || v.length > 1 || !v.every(validHex))) return null;
      if (v != null) out[key] = v;
    } else if (key === "effect") {
      if (v != null && !EFFECTS.has(v)) return null;
      if (v != null) out[key] = v;
    } else if (key === "motion") {
      if (v != null && !MOTIONS.has(v)) return null;
      if (v != null) out[key] = v;
    } else if (["before", "after"].includes(key)) {
      if (!validSymbol(v)) return null;
      if (v != null) out[key] = v;
    } else {
      if (v != null && typeof v !== "boolean") return null;
      if (v != null) out[key] = v;
    }
  }
  const stops = 1 + (out.mid?.length || 0) + (out.to ? 1 : 0);
  if (out.mid?.length && !out.to) return null;
  if (stops > 3) return null;
  if (part && !["level", "tag", "rank"].includes(part) && (out.open != null || out.close != null)) return null;
  if (part !== "rank" && out.plus != null) return null;
  if (!["level", "rank", "tag", "name"].includes(part) && out.chain === true) return null;
  return out;
}

/**
 * Validate and copy the public CustomizerSettings JSON shape. Unknown fields are
 * intentionally discarded; invalid known fields reject the entire submission.
 * Returns null for malformed settings, never throws.
 */
export function normalizeCustomizerSettings(input, owner = false) {
  try {
    if (!isRecord(input) || typeof input.enabled !== "boolean" || !validHex(input.color) ||
        typeof input.stat !== "string" || input.stat.length > 64) return null;
    const out = { color: input.color, stat: input.stat };
    const boolFields = ["enabled", "colorName", "colorLevel", "teamTag"];
    for (const key of boolFields) {
      if (Object.hasOwn(input, key) && typeof input[key] !== "boolean") return null;
      if (Object.hasOwn(input, key)) out[key] = input[key];
    }
    if (input.colorTo != null) {
      if (!validHex(input.colorTo)) return null;
      out.colorTo = input.colorTo;
    }
    if (input.teamTagIn != null) {
      if (!validPlaces(input.teamTagIn)) return null;
      out.teamTagIn = input.teamTagIn;
    }
    if (input.in != null) {
      if (!isRecord(input.in)) return null;
      const places = {};
      for (const [part, value] of Object.entries(input.in)) {
        if (!["logo", "name", "level", "rank", "stat"].includes(part)) continue;
        if (part === "stat" && value === null) { places[part] = null; continue; }
        if (!validPlaces(value, part === "stat")) return null;
        places[part] = value;
      }
      out.in = places;
    }
    if (input.colors != null) {
      if (!isRecord(input.colors)) return null;
      const colors = {};
      for (const [part, value] of Object.entries(input.colors)) {
        if (!PARTS.has(part)) continue;
        if (value === null) { colors[part] = null; continue; }
        const normalized = normalizePartColor(value, part);
        if (!normalized) return null;
        colors[part] = normalized;
      }
      out.colors = colors;
    }
    if (input.look != null) {
      if (!isRecord(input.look)) return null;
      const look = {};
      if (input.look.size != null) {
        const n = input.look.size;
        if (typeof n !== "number" || !Number.isFinite(n) || n < 0.25 || n > 1 ||
            Math.abs(n / 0.05 - Math.round(n / 0.05)) > 0.001) return null;
        look.size = n;
      }
      for (const key of ["before", "after"]) {
        if (input.look[key] != null) {
          if (!validSymbol(input.look[key])) return null;
          look[key] = input.look[key];
        }
      }
      out.look = look;
    }
    if (input.nick != null) {
      if (typeof input.nick !== "string") return null;
      const plain = stripCodes(input.nick).trim();
      if (input.nick.length > 100 || !/^[A-Za-z0-9 _.\-★☆✦❤]{1,24}$/.test(plain)) return null;
      out.nick = input.nick;
    }
    if (owner) {
      if (Object.hasOwn(input, "ownerLabel") && typeof input.ownerLabel !== "string") return null;
      if (Object.hasOwn(input, "ownerColor") && !validHex(input.ownerColor)) return null;
      if (Object.hasOwn(input, "ownerIcon") && !SYMBOLS.includes(input.ownerIcon)) return null;
      if (input.ownerLabel != null) out.ownerLabel = input.ownerLabel.replace(/[^A-Za-z0-9_]/g, "").slice(0, 16) || "OWNER";
      if (input.ownerColor != null) out.ownerColor = input.ownerColor;
      if (input.ownerIcon != null) out.ownerIcon = input.ownerIcon;
    }
    return out;
  } catch {
    return null;
  }
}

export function readCustomizerSettings(raw, owner = false) {
  try {
    const parsed = JSON.parse(raw);
    if (!isRecord(parsed)) return null;
    // Older exports/records may contain symbols damaged by a previous encoding
    // conversion. Drop only those optional decorations so the rest of the
    // player's valid customization remains available.
    const input = structuredClone(parsed);
    const cleanSymbol = (object, key) => {
      if (isRecord(object) && object[key] != null && !SYMBOLS.includes(object[key])) delete object[key];
    };
    cleanSymbol(input.look, "before");
    cleanSymbol(input.look, "after");
    if (isRecord(input.colors)) {
      for (const part of Object.values(input.colors)) {
        cleanSymbol(part, "before");
        cleanSymbol(part, "after");
      }
    }
    if (owner) cleanSymbol(input, "ownerIcon");
    return normalizeCustomizerSettings(input, owner);
  } catch {
    return null;
  }
}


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
  const saved = row ? readCustomizerSettings(row.settings, owner) : null;
  const settings = saved || (owner ? {
    ...DEFAULTS, teamTag: true, teamTagIn: ["head", "tab", "chat"],
    in: { ...DEFAULTS.in, tag: ["head", "tab", "chat"] },
    colors: { ...DEFAULTS.colors, tag: { color: "#55FFFF" } },
  } : DEFAULTS);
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
    const now = Date.now(), window = Math.floor(now / 60000) * 60000;
    const ip = request.headers.get("CF-Connecting-IP") || "unknown";
    const ipBucket = "ip:" + await sha(ip + ":" + window);
    // D1 UPSERTs serialize increments across Worker isolates; this is not an in-memory limiter.
    const ipAllowed = await takeLoginLimit(env, ipBucket, window, 10);
    const globalAllowed = ipAllowed && await takeLoginLimit(env, "global", window, 120);
    if (!ipAllowed || !globalAllowed) return tooManyLogins();
    const serverId = "se-" + hex(16);
    await env.DB.batch([
      env.DB.prepare("DELETE FROM logins WHERE created < ?").bind(now - 120000),
      env.DB.prepare("DELETE FROM login_limits WHERE window < ?").bind(window - 120000),
      env.DB.prepare("DELETE FROM revoked_keys WHERE expires_at < ?").bind(now),
      env.DB.prepare("INSERT INTO logins (server_id, created) VALUES (?, ?)").bind(serverId, now),
    ]);
    return json({ success: true, data: { serverId } });
  }
  if (path === "/auth/mojang/finish") {
    if (!post) return methodNotAllowed("POST");
    const bounded = await readBoundedBody(request, MAX_AUTH_BODY_BYTES);
    if (bounded.tooLarge) return fail("TOO_LARGE", "Login proof is too large");
    const raw = bounded.text;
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
    const keyId = hex(16);
    const created = Date.now();
    const expiresAt = created + SESSION_TTL_MS;
    // One Minecraft account can be signed in on several PCs. Keep a small set of
    // independent keys instead of invalidating every other installation on login.
    await env.DB.batch([
      env.DB.prepare("INSERT INTO users (uuid, name, key_hash) VALUES (?, ?, ?) ON CONFLICT(uuid) DO UPDATE SET name = excluded.name, key_hash = excluded.key_hash")
        .bind(profile.id, profile.name, keyHash),
      env.DB.prepare("INSERT INTO user_keys (key_hash, uuid, created, key_id, expires_at) VALUES (?, ?, ?, ?, ?) ON CONFLICT(key_hash) DO UPDATE SET uuid = excluded.uuid, created = excluded.created, key_id = excluded.key_id, expires_at = excluded.expires_at")
        .bind(keyHash, profile.id, created, keyId, expiresAt),
      // Always retain the key just issued, even if two logins for this account
      // finish in the same millisecond and their random hashes sort differently.
      env.DB.prepare("DELETE FROM user_keys WHERE uuid = ? AND key_hash != ? AND key_hash NOT IN (SELECT key_hash FROM user_keys WHERE uuid = ? AND key_hash != ? ORDER BY created DESC, key_hash DESC LIMIT 7)")
        .bind(profile.id, keyHash, profile.id, keyHash),
    ]);
    return json({ success: true, data: { key, keyId, expiresAt, uuid: profile.id } });
  }

  // Public list everyone's mod reads
  if (path === "/badges") {
    if (request.method !== "GET") return methodNotAllowed("GET");
    // A global revision must change when any player's settings change, not only when the newest row changes.
    const v = await env.DB.prepare("SELECT COUNT(*) AS n, CAST(COALESCE(SUM(updated), 0) AS TEXT) AS revision FROM customizers").first();
    const version = await sha(SUPPORTER_REVISION + ":" + v.n + ":" + v.revision);
    if (url.searchParams.get("v") === version) return json({ Success: true, version, unchanged: true });
    const { results } = await env.DB.prepare("SELECT c.uuid, u.name, c.settings FROM customizers c JOIN users u ON u.uuid = c.uuid ORDER BY c.updated DESC LIMIT 2000").all();
    const valid = results.flatMap((r) => {
      const settings = readCustomizerSettings(r.settings, isOwner(r.uuid));
      return settings ? [{ ...r, settings }] : [];
    });
    const owner = valid.find((r) => isOwner(r.uuid));
    const ownerSettings = owner?.settings || {};
    const ownerLabel = ownerSettings.ownerLabel || "OWNER", ownerColor = ownerSettings.ownerColor || "#FFD54A";
    const team = owner ? [{ uuid: owner.uuid, name: owner.name, rank: "owner", tagIn: ["head", "tab", "chat"] }] : [];
    return json({ Success: true, version, badges: valid.map((r) => entry(r.uuid, r.name, r.settings)), team, ranks: { supporter: { label: "SUPPORTER", tag: null, color: "#55FFFF" }, ...(owner ? { owner: { label: ownerLabel, tag: ownerLabel, color: ownerColor } } : {}) } });
  }

  const key = request.headers.get("x-se-key");
  const keyHash = key && await sha(key);
  // All accepted sessions live in user_keys so expiry and individual revocation apply uniformly.
  const now = Date.now();
  const revoked = keyHash && await env.DB.prepare("SELECT 1 FROM revoked_keys WHERE key_hash = ? AND expires_at > ?")
    .bind(keyHash, now).first();
  if (revoked) return fail("SESSION_REVOKED", "This sign-in session was revoked");
  const user = keyHash && await env.DB.prepare(
    "SELECT u.uuid, u.name FROM user_keys k JOIN users u ON u.uuid = k.uuid WHERE k.key_hash = ? AND k.expires_at > ? LIMIT 1"
  ).bind(keyHash, now).first();
  if (!user) return fail("INVALID_KEY", "Not signed in");

  if (path === "/auth/keys" && request.method === "GET") {
    const { results } = await env.DB.prepare(
      "SELECT key_id AS keyId, created, expires_at AS expiresAt, key_hash FROM user_keys WHERE uuid = ? AND expires_at > ? ORDER BY created DESC"
    ).bind(user.uuid, now).all();
    return json({ Success: true, sessions: results.map(({ keyId, created, expiresAt, key_hash }) => ({
      keyId, createdAt: created, expiresAt, current: key_hash === keyHash,
    })) });
  }

  if (path === "/auth/keys") return methodNotAllowed("GET");

  const revokeSession = path.match(/^\/auth\/keys\/([a-f0-9]{32})\/revoke$/);
  if (revokeSession && post) {
    const keyRow = await env.DB.prepare("SELECT key_hash, expires_at FROM user_keys WHERE uuid = ? AND key_id = ?")
      .bind(user.uuid, revokeSession[1]).first();
    if (!keyRow) return fail("SESSION_NOT_FOUND", "That sign-in session is no longer active");
    await env.DB.batch([
      env.DB.prepare("INSERT OR REPLACE INTO revoked_keys (key_hash, uuid, expires_at, revoked_at) VALUES (?, ?, ?, ?)")
        .bind(keyRow.key_hash, user.uuid, keyRow.expires_at, now),
      env.DB.prepare("DELETE FROM user_keys WHERE uuid = ? AND key_id = ?").bind(user.uuid, revokeSession[1]),
    ]);
    return json({ Success: true });
  }
  if (path.startsWith("/auth/keys/")) return methodNotAllowed("GET, POST");

  if (path === "/badge") {
    if (request.method !== "GET" && !post) return methodNotAllowed("GET, POST");
    if (!post) return json(await own(env, user));
    const bounded = await readBoundedBody(request, 8000);
    if (bounded.tooLarge) return fail("TOO_LARGE", "Settings are too large");
    const text = bounded.text;
    let input; try { input = JSON.parse(text); } catch { return fail("BAD_REQUEST", "Bad request"); }
    const s = normalizeCustomizerSettings(input, isOwner(user.uuid));
    if (!s) return fail("BAD_REQUEST", "Invalid customization settings");
    if (s.nick != null) {
      const plain = stripCodes(s.nick).trim();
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

  const bounded = await readBoundedBody(request, MAX_CLOUD_BODY_BYTES);
  if (bounded.tooLarge) return fail("TOO_LARGE", "Your save is too large for Cloud Sync");
  let body;
  try { body = JSON.parse(bounded.text || "{}"); } catch { return fail("BAD_REQUEST", "Bad request"); }
  if (!body || typeof body !== "object" || Array.isArray(body) || typeof body.data !== "string") return fail("BAD_REQUEST", "Bad request");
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

import test from "node:test";
import assert from "node:assert/strict";
import { normalizeCustomizerSettings, readCustomizerSettings, readBoundedBody, takeLoginLimit } from "./worker.js";

const valid = () => ({
  enabled: true,
  stat: "none",
  color: "#FF5263",
  colorTo: "#FFB3BA",
  colorName: true,
  colorLevel: false,
  teamTag: false,
  teamTagIn: ["head", "tab", "chat"],
  in: {
    logo: [],
    name: ["head", "tab", "chat"],
    level: [],
    rank: [],
    stat: ["head"],
  },
  colors: {
    stat: { color: "#FF8791", to: "#FF5263", effect: "wave", motion: "none" },
    name: { color: "#FF5263", to: "#FFB3BA", effect: "wave", bold: true },
    level: { color: "#FF8791", open: "#FF8791", close: "#FF8791" },
    tag: { color: "#FF5263", open: "#AAAAAA", close: "#AAAAAA", chain: true },
    rank: { color: "#FF5263", plus: "#FFD166" },
  },
  look: { size: 0.6, before: "◆" },
  nick: "Example",
});

test("accepts a complete valid settings object", () => {
  assert.deepEqual(normalizeCustomizerSettings(valid()), valid());
});

test("drops unknown root and nested fields", () => {
  const input = valid();
  input.untrusted = { arbitrary: true };
  input.colors.name.untrusted = "ignored";
  const result = normalizeCustomizerSettings(input);
  assert.equal("untrusted" in result, false);
  assert.equal("untrusted" in result.colors.name, false);
});

test("rejects wrong root field types and missing required fields", () => {
  for (const mutate of [
    (s) => { s.enabled = "true"; },
    (s) => { s.stat = 42; },
    (s) => { s.color = "#FFF"; },
    (s) => { delete s.enabled; },
  ]) {
    const input = valid(); mutate(input);
    assert.equal(normalizeCustomizerSettings(input), null);
  }
});

test("rejects invalid team tag locations", () => {
  for (const value of [["head", "outside"], "head", ["head", "head"], ["head", 4]]) {
    const input = valid(); input.teamTagIn = value;
    assert.equal(normalizeCustomizerSettings(input), null);
  }
});

test("rejects invalid per-part locations and non-head stat locations", () => {
  const bad = valid(); bad.in.name = ["head", "bogus"];
  assert.equal(normalizeCustomizerSettings(bad), null);
  const stat = valid(); stat.in.stat = ["tab"];
  assert.equal(normalizeCustomizerSettings(stat), null);
});

test("rejects malformed colors, gradients, effects and typed flags", () => {
  const cases = [
    (s) => { s.colors.name.color = "#fff"; },
    (s) => { s.colors.name.to = "red"; },
    (s) => { s.colors.name.mid = ["#FFFFFF", "#000000"]; },
    (s) => { s.colors.name.effect = "unknown"; },
    (s) => { s.colors.name.bold = "yes"; },
    (s) => { s.colors.name.plus = "#FFFFFF"; },
    (s) => { s.colors.stat.open = "#FFFFFF"; },
  ];
  for (const mutate of cases) {
    const input = valid(); mutate(input);
    assert.equal(normalizeCustomizerSettings(input), null);
  }
});

test("rejects invalid look sizes and symbols", () => {
  for (const size of [0.2, 1.05, 0.61, "0.6", NaN]) {
    const input = valid(); input.look.size = size;
    assert.equal(normalizeCustomizerSettings(input), null);
  }
  const symbol = valid(); symbol.look.before = "☂";
  assert.equal(normalizeCustomizerSettings(symbol), null);
});

test("accepts nullable model fields and the documented size range", () => {
  const input = valid();
  input.teamTagIn = null;
  input.in.stat = null;
  input.colors.name.to = null;
  input.colors.tag = null;
  input.look = { size: 1 };
  assert.ok(normalizeCustomizerSettings(input));
});

test("owner-only fields are stripped from ordinary users", () => {
  const input = valid();
  input.ownerLabel = "ADMIN";
  input.ownerIcon = "♛";
  const result = normalizeCustomizerSettings(input, false);
  assert.equal("ownerLabel" in result, false);
  assert.equal("ownerIcon" in result, false);
});

test("owner fields are validated and sanitized", () => {
  const input = valid();
  input.ownerLabel = "OWNER!!";
  input.ownerColor = "#AABBCC";
  input.ownerIcon = "♛";
  const result = normalizeCustomizerSettings(input, true);
  assert.equal(result.ownerLabel, "OWNER");
  assert.equal(normalizeCustomizerSettings({ ...valid(), ownerIcon: "☂" }, true), null);
});

test("malformed stored JSON and malformed records are rejected individually", () => {
  const good = JSON.stringify(valid());
  assert.ok(readCustomizerSettings(good));
  assert.equal(readCustomizerSettings("{not-json"), null);
  assert.equal(readCustomizerSettings(JSON.stringify({ ...valid(), colors: { name: 5 } })), null);
  const damagedSymbol = readCustomizerSettings(JSON.stringify({ ...valid(), look: { size: 0.6, before: "â—†" } }));
  assert.ok(damagedSymbol);
  assert.equal(damagedSymbol.look.before, undefined);
  const rows = [good, "{bad", JSON.stringify({ ...valid(), look: { size: 4 } }), good];
  const usable = rows.flatMap((row) => {
    const settings = readCustomizerSettings(row);
    return settings ? [settings] : [];
  });
  assert.equal(usable.length, 2);
});


test("bounded body reader accepts a body within its byte limit", async () => {
  const request = new Request("https://example.test/upload", { method: "POST", body: JSON.stringify({ data: "small" }) });
  const result = await readBoundedBody(request, 64);
  assert.equal(result.tooLarge, false);
  assert.equal(JSON.parse(result.text).data, "small");
});

test("bounded body reader rejects an oversized streamed body without buffering the rest", async () => {
  let cancelled = false;
  const body = new ReadableStream({
    start(controller) {
      controller.enqueue(new Uint8Array(8));
      controller.enqueue(new Uint8Array(8));
      controller.enqueue(new Uint8Array(8));
    },
    cancel() { cancelled = true; },
  });
  const request = new Request("https://example.test/upload", { method: "POST", body, duplex: "half" });
  const result = await readBoundedBody(request, 12);
  assert.equal(result.tooLarge, true);
  assert.equal(cancelled, true);
});

test("bounded body reader rejects an oversized declared content length before reading", async () => {
  const request = new Request("https://example.test/upload", {
    method: "POST", headers: { "Content-Length": "1000" }, body: "small",
  });
  const result = await readBoundedBody(request, 12);
  assert.equal(result.tooLarge, true);
});


test("login limiter enforces a durable per-bucket threshold", async () => {
  const counts = new Map();
  const env = {
    DB: {
      prepare() {
        return {
          bind(bucket, window) {
            return {
              async first() {
                const key = `${bucket}:${window}`;
                const hits = (counts.get(key) || 0) + 1;
                counts.set(key, hits);
                return { hits };
              },
            };
          },
        };
      },
    },
  };
  for (let attempt = 0; attempt < 10; attempt++) {
    assert.equal(await takeLoginLimit(env, "ip:test", 60000, 10), true);
  }
  assert.equal(await takeLoginLimit(env, "ip:test", 60000, 10), false);
  assert.equal(await takeLoginLimit(env, "ip:test", 120000, 10), true);
  assert.equal(await takeLoginLimit(env, "global", 60000, 120), true);
});

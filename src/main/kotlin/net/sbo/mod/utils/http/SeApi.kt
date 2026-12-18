package net.sbo.mod.utils.http

import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import net.sbo.mod.customizer.CustomizerSettings
import net.sbo.mod.utils.data.CloudUploadRequest
import net.sbo.mod.SBO
import net.sbo.mod.utils.Player
import net.sbo.mod.utils.data.LocalStore
import net.sbo.mod.utils.data.cloud.CloudSync
import java.security.KeyFactory
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec
import java.time.Instant
import java.util.Base64
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Client for the Shorned's Extras backend: Cloud Sync and the name customizer.
 * It has its own key; the SBO key is never sent here. Sign-in uses Mojang signatures; your login token is never sent here.
 */
object SeApi {
    private const val URL = "https://custom-names.taemadethisacc.workers.dev"
    private val store = LocalStore("se-auth.json")
    private val revoked = LocalStore("se-auth-revoked.json")
    private val waiting = mutableMapOf<String, MutableList<(Boolean) -> Unit>>()
    private val json = Json { encodeDefaults = false }

    fun key(account: String = Player.accountUuid()): String = store[account].orEmpty()

    fun publicGet(path: String): HttpRequestHandle = Http.sendGetRequest("$URL$path")

    fun get(path: String): HttpRequestHandle = authed { Http.sendGetRequest("$URL$path", it) }

    fun post(path: String, body: String = "{}"): HttpRequestHandle = authed { Http.sendPostRequest("$URL$path", body, it) }

    private fun authed(send: (Map<String, String>) -> HttpRequestHandle): HttpRequestHandle {
        val outer = HttpRequestHandle()
        val account = Player.accountUuid()
        fun attempt() {
            ensureKey(account) { ok ->
                if (Player.accountUuid() != account) return@ensureKey outer.complete(failure("Could not sign in with Mojang, try again in a minute."))
                if (!ok) {
                    val message = if (revoked[account] == "true") {
                        "This SE sign-in is no longer valid. Run /sesignin to sign in again."
                    } else {
                        "Could not sign in with Mojang, try again in a minute."
                    }
                    return@ensureKey outer.complete(failure(message))
                }
                send(mapOf("x-se-key" to key(account)))
                    .result { response ->
                        val text = response.body?.string().orEmpty()
                        if ("SESSION_REVOKED" in text) {
                            store[account] = null
                            revoked[account] = "true"
                            outer.complete(response.copy(body = ResponseBody(text.byteInputStream())))
                        } else if ("INVALID_KEY" in text) {
                            // Do not silently reauthenticate a key that the server no longer accepts.
                            // Otherwise an installation evicted by the eight-session cap could log
                            // itself back in on its next request and evict another PC in turn.
                            store[account] = null
                            revoked[account] = "true"
                            outer.complete(response.copy(body = ResponseBody(text.byteInputStream())))
                        } else {
                            outer.complete(response.copy(body = ResponseBody(text.byteInputStream())))
                        }
                    }
                    .error { outer.fail(it) }
            }
        }
        attempt()
        return outer
    }

    private fun failure(message: String): HttpResponse {
        val body = Gson().toJson(mapOf("Success" to false, "Error" to message))
        return HttpResponse(200, "OK", ResponseBody(body.byteInputStream()))
    }


    fun customizers(knownVersion: String?): HttpRequestHandle =
        publicGet("/badges" + knownVersion?.let { "?v=${encode(it)}" }.orEmpty())

    fun ownCustomizer(): HttpRequestHandle = get("/badge")

    fun saveCustomizer(settings: CustomizerSettings): HttpRequestHandle =
        post("/badge", json.encodeToString(settings))

    /** Active SE sign-in sessions for this Minecraft account; each can be revoked independently. */
    fun sessions(): HttpRequestHandle = get("/auth/keys")

    /** Explicitly permit this PC to sign in again after its session was revoked. */
    fun signInAgain() {
        val account = Player.accountUuid()
        revoked[account] = null
        store[account] = null
    }

    /** Revoke one sign-in session by its opaque server-issued ID. */
    fun revokeSession(keyId: String): HttpRequestHandle = post("/auth/keys/${encode(keyId)}/revoke")

    fun cloudStatus(): HttpRequestHandle = get("/cloudSync")

    fun cloudDownload(slot: String): HttpRequestHandle = get("/cloudSync/${encode(slot)}")

    fun cloudUpload(slot: String, request: CloudUploadRequest): HttpRequestHandle =
        post("/cloudSync/${encode(slot)}", json.encodeToString(request))

    fun cloudDelete(slot: String): HttpRequestHandle = post("/cloudSync/${encode(slot)}/delete")

    private fun encode(value: String): String = URLEncoder.encode(value, StandardCharsets.UTF_8)

    /** One login at a time, everyone waiting gets its outcome. */
    private fun ensureKey(account: String, done: (Boolean) -> Unit) {
        if (revoked[account] == "true") return done(false)
        if (key(account).isNotBlank()) return done(true)
        val first = synchronized(waiting) {
            val callbacks = waiting.getOrPut(account) { mutableListOf() }
            callbacks += done
            callbacks.size == 1
        }
        if (first) login(account)
    }

    private fun finished(account: String, ok: Boolean) {
        val callbacks = synchronized(waiting) { waiting.remove(account).orEmpty() }
        callbacks.forEach { it(ok) }
    }

    private fun data(text: String) = JsonParser.parseString(text).asJsonObject.getAsJsonObject("data")

    /** The key pair Mojang signs for this account. */
    private class Certificate(val privateKey: PrivateKey, val publicKey: String, val signature: String, val expiresAt: Long)

    /**
     * Asked from Mojang directly: chat privacy mods leave the game without its own key pair.
     * The login token only goes to Mojang.
     */
    private fun login(account: String) {
        val profileId = SBO.mc.user.profileId.toString().replace("-", "").lowercase()
        val accessToken = SBO.mc.user.accessToken
        if (account != profileId) {
            finished(account, false)
            return
        }

        Http.sendPostRequest(
            "https://api.minecraftservices.com/player/certificates",
            "",
            mapOf("Authorization" to "Bearer $accessToken"),
        )
            .result { response ->
                val text = response.body?.string().orEmpty()
                runCatching { certificate(text) }
                    .onSuccess { start(it, account, profileId) }
                    .onFailure {
                        SBO.logger.warn("[SE] no certificate from Mojang, status ${response.code}: ${it.javaClass.simpleName}")
                        finished(account, false)
                    }
            }
            .error {
                SBO.logger.warn("[SE] could not reach Mojang: ${it.message}")
                finished(account, false)
            }
    }

    private fun certificate(text: String): Certificate {
        val json = JsonParser.parseString(text).asJsonObject
        val pair = json.getAsJsonObject("keyPair")
        val privateKey = KeyFactory.getInstance("RSA")
            .generatePrivate(PKCS8EncodedKeySpec(pem(pair.get("privateKey").asString)))
        return Certificate(
            privateKey,
            Base64.getEncoder().encodeToString(pem(pair.get("publicKey").asString)),
            json.get("publicKeySignatureV2").asString,
            Instant.parse(json.get("expiresAt").asString).toEpochMilli(),
        )
    }

    private fun pem(text: String): ByteArray =
        Base64.getMimeDecoder().decode(text.lines().filterNot { it.startsWith("-----") }.joinToString(""))

    private fun start(keys: Certificate, account: String, profileId: String) {
        if (Player.accountUuid() != account) return finished(account, false)
        Http.sendPostRequest("$URL/auth/mojang/start")
            .result { response ->
                runCatching { data(response.body?.string().orEmpty()).get("serverId").asString }
                    .onSuccess { profile(keys, it, account, profileId) }
                    .onFailure { finished(account, false) }
            }
            .error { finished(account, false) }
    }

    /** The signed profile from Mojang proves which name belongs to the account. */
    private fun profile(keys: Certificate, serverId: String, account: String, profileId: String) {
        if (Player.accountUuid() != account) return finished(account, false)
        Http.sendGetRequest("https://sessionserver.mojang.com/session/minecraft/profile/$profileId?unsigned=false")
            .result { response ->
                runCatching {
                    val textures = JsonParser.parseString(response.body?.string().orEmpty()).asJsonObject
                        .getAsJsonArray("properties")
                        .map { it.asJsonObject }
                        .first { it.get("name").asString == "textures" }
                    finish(keys, serverId, textures.get("value").asString, textures.get("signature").asString, account, profileId)
                }.onFailure {
                    SBO.logger.warn("[SE] login failed: ${it.message}")
                    finished(account, false)
                }
            }
            .error { finished(account, false) }
    }

    private fun finish(keys: Certificate, serverId: String, value: String, signature: String, account: String, profileId: String) {
        val proof = Signature.getInstance("SHA256withRSA").run {
            initSign(keys.privateKey)
            update(serverId.toByteArray())
            sign()
        }
        val base64 = Base64.getEncoder()
        val body = Gson().toJson(
            mapOf(
                "serverId" to serverId,
                "profileValue" to value,
                "profileSignature" to signature,
                "publicKey" to keys.publicKey,
                "expiresAt" to keys.expiresAt,
                "keySignature" to keys.signature,
                "proof" to base64.encodeToString(proof),
            )
        )
        Http.sendPostRequest("$URL/auth/mojang/finish", body)
            .result { response ->
                val text = response.body?.string().orEmpty()
                val result = runCatching { data(text) }.getOrNull()
                val key = result?.get("key")?.asString
                val uuid = result?.get("uuid")?.asString?.replace("-", "")?.lowercase()
                if (key.isNullOrBlank() || uuid != profileId || Player.accountUuid() != account) {
                    SBO.logger.warn("[SE] login refused: response did not match the active Minecraft account")
                    return@result finished(account, false)
                }
                SBO.mc.execute {
                    if (Player.accountUuid() != account) {
                        finished(account, false)
                        return@execute
                    }
                    store[account] = key
                    finished(account, true)
                    CloudSync.onSeKeySet()
                }
            }
            .error { finished(account, false) }
    }
}

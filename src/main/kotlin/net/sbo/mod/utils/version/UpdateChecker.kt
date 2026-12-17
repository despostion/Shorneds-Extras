package net.sbo.mod.utils.version

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import net.sbo.mod.SBO
import net.sbo.mod.utils.chat.Chat
import net.sbo.mod.utils.events.Register
import net.sbo.mod.utils.events.annotations.SboModule
import net.sbo.mod.utils.http.Http
import net.sbo.mod.utils.overlay.HudToast
import net.sbo.mod.utils.game.World

@Serializable
private data class GitHubRelease(
    @SerialName("tag_name") val tagName: String,
    @SerialName("html_url") val htmlUrl: String,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    val assets: List<GitHubReleaseAsset> = emptyList(),
)

@Serializable
private data class GitHubReleaseAsset(val name: String)

@SboModule
object UpdateChecker {
    private const val RECHECK_INTERVAL_HOURS = 8
    private const val RECHECK_INTERVAL_TICKS = 20 * 60 * 60 * RECHECK_INTERVAL_HOURS
    private const val RELEASES_API = "https://api.github.com/repos/despostion/Shorneds-Extras/releases/latest"
    private const val RELEASES_PAGE = "https://github.com/despostion/Shorneds-Extras/releases"
    private val RELEASE_JSON = Json { ignoreUnknownKeys = true }
    private val VERSION_REGEX = Regex("""(\d+\.\d+\.\d+|\d+\.\d+)""")
    private val PRE_RELEASE_REGEX = Regex("""(alpha|beta|rc|pre|snapshot)""", RegexOption.IGNORE_CASE)

    @Volatile
    private var latestVersion: String? = null

    @Volatile
    private var latestReleaseUrl: String? = null

    @Volatile
    private var announcedVersion: String? = null

    @Volatile
    var isUpdateAvailable = false
        private set

    private fun String.extractCoreVersion(): String = VERSION_REGEX.find(this)?.value ?: this

    private fun String.isPreRelease(): Boolean = PRE_RELEASE_REGEX.containsMatchIn(this)

    /** Compares numeric version components; a stable release wins over a prerelease of the same version. */
    private fun compareCore(a: String, b: String): Int {
        val pa = a.split('.').map { it.toIntOrNull() ?: 0 }
        val pb = b.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val diff = pa.getOrElse(i) { 0 } - pb.getOrElse(i) { 0 }
            if (diff != 0) return diff
        }
        return 0
    }

    private fun isNewer(latest: String, local: String): Boolean {
        val cmp = compareCore(latest.extractCoreVersion(), local.extractCoreVersion())
        if (cmp != 0) return cmp > 0
        return local.isPreRelease() && !latest.isPreRelease()
    }

    fun init() {
        check()
        Register.onTick(RECHECK_INTERVAL_TICKS) { check() }
    }

    fun check() {
        val gameVersion = SBO.mcVersion
        val request = Http.sendGetRequest(
            RELEASES_API,
            mapOf("Accept" to "application/vnd.github+json", "X-GitHub-Api-Version" to "2022-11-28"),
        )
        request.result { response ->
            if (response.code == 404) {
                // A private repo or one without a published release is expected during development.
                latestVersion = null
                latestReleaseUrl = null
                isUpdateAvailable = false
                return@result
            }
            if (!response.isSuccessful) {
                SBO.logger.debug("SE update check returned HTTP ${response.code}")
                return@result
            }

            val release = try {
                RELEASE_JSON.decodeFromString<GitHubRelease>(response.body?.string().orEmpty())
            } catch (error: Exception) {
                SBO.logger.warn("Could not read the SE GitHub release data", error)
                return@result
            }

            val matchingJar = release.assets.any { asset ->
                asset.name.endsWith("+$gameVersion-fabric.jar", ignoreCase = true)
            }
            val version = release.tagName.removePrefix("v")
            if (!release.draft && !release.prerelease && matchingJar && isNewer(version, SBO.version)) {
                latestVersion = version
                latestReleaseUrl = release.htmlUrl.ifBlank { RELEASES_PAGE }
                isUpdateAvailable = true
                SBO.logger.info("SE update available for Minecraft $gameVersion: $version")
                SBO.mc.execute {
                    if (World.isInSkyblock()) printUpdateMessage()
                }
            } else {
                latestVersion = null
                latestReleaseUrl = null
                isUpdateAvailable = false
            }
        }.error { error ->
            SBO.logger.debug("SE update check failed: ${error.message}")
        }
    }

    internal fun printUpdateMessage() {
        val version = latestVersion ?: return
        if (announcedVersion == version) return
        announcedVersion = version
        val versionUrl = latestReleaseUrl ?: RELEASES_PAGE
        val breakLine = Chat.getChatBreak(" ", "§a§m")

        HudToast.show("Update available: $version", "info", "SE")

        Chat.chat(breakLine)
        Chat.clickableChat(
            "§6[SE] §eUpdate available: §a$version §b[View release]",
            "§eOpen the Shorned's Extras GitHub release",
        ) { SBO.openInBrowser(versionUrl) }
        Chat.chat(breakLine)
    }
}

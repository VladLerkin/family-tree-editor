package com.family.tree.core.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

data class ReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long,
)

data class AppUpdateInfo(
    val version: String,
    val tagName: String,
    val releaseUrl: String,
    val releaseNotes: String,
    val asset: ReleaseAsset?,
)

enum class UpdateInstallAction {
    MACOS_DMG,
    WINDOWS_MSI,
    LINUX_DEB,
    ANDROID_APK,
}

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val currentVersion: String) : UpdateState
    data class Available(val info: AppUpdateInfo) : UpdateState
    data class Downloading(val info: AppUpdateInfo, val progress: Float?) : UpdateState
    data class ReadyToInstall(val info: AppUpdateInfo, val message: String) : UpdateState
    data class Error(val message: String, val info: AppUpdateInfo? = null) : UpdateState
}

interface AppUpdateInstaller {
    val platformLabel: String
    val targetAssetExtensions: List<String>
    val installAction: UpdateInstallAction

    suspend fun fetchLatestReleaseJson(apiUrl: String): Result<String>
    suspend fun downloadAndInstall(
        info: AppUpdateInfo,
        onProgress: (Float?) -> Unit,
    ): Result<String>
}

class AppUpdateManager(
    val installer: AppUpdateInstaller,
    private val repoOwner: String = DEFAULT_REPO_OWNER,
    private val repoName: String = DEFAULT_REPO_NAME,
) {
    private val latestReleaseApiUrl: String
        get() = "https://api.github.com/repos/$repoOwner/$repoName/releases/latest"

    suspend fun checkForUpdate(currentVersion: String): Result<AppUpdateInfo?> {
        val normalizedCurrent = normalizeVersion(currentVersion)
        if (normalizedCurrent.isBlank()) {
            return Result.failure(IllegalStateException("Unable to determine current app version"))
        }
        return installer.fetchLatestReleaseJson(latestReleaseApiUrl).mapCatching { body ->
            parseGitHubRelease(
                jsonBody = body,
                currentVersion = normalizedCurrent,
                targetExtensions = installer.targetAssetExtensions,
                repoOwner = repoOwner,
                repoName = repoName,
            )
        }
    }

    suspend fun downloadAndInstall(
        info: AppUpdateInfo,
        onProgress: (Float?) -> Unit,
    ): Result<String> = installer.downloadAndInstall(info, onProgress)

    companion object {
        const val DEFAULT_REPO_OWNER = "VladLerkin"
        const val DEFAULT_REPO_NAME = "family-tree-editor"
    }
}

@Serializable
internal data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val body: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    val assets: List<GitHubAssetDto> = emptyList(),
)

@Serializable
internal data class GitHubAssetDto(
    val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
    val size: Long = 0L,
)

private val updateJson = Json { ignoreUnknownKeys = true }

internal fun normalizeVersion(raw: String): String =
    raw.trim()
        .removePrefix("v")
        .removePrefix("V")
        .substringBefore("-")
        .substringBefore("+")
        .trim()

internal fun isNewerVersion(remoteVersion: String, currentVersion: String): Boolean {
    val remoteParts = normalizeVersion(remoteVersion)
        .split(".")
        .mapNotNull { it.toIntOrNull() }
    val currentParts = normalizeVersion(currentVersion)
        .split(".")
        .mapNotNull { it.toIntOrNull() }

    if (remoteParts.isEmpty() || currentParts.isEmpty()) return false

    val maxLen = maxOf(remoteParts.size, currentParts.size)
    for (i in 0 until maxLen) {
        val r = remoteParts.getOrElse(i) { 0 }
        val c = currentParts.getOrElse(i) { 0 }
        if (r != c) return r > c
    }
    return false
}

internal fun parseGitHubRelease(
    jsonBody: String,
    currentVersion: String,
    targetExtensions: List<String>,
    repoOwner: String = AppUpdateManager.DEFAULT_REPO_OWNER,
    repoName: String = AppUpdateManager.DEFAULT_REPO_NAME,
): AppUpdateInfo? {
    val dto = updateJson.decodeFromString(GitHubReleaseDto.serializer(), jsonBody)
    if (dto.draft || dto.prerelease) return null
    val remoteVersion = normalizeVersion(dto.tagName)
    if (!isNewerVersion(remoteVersion, currentVersion)) return null

    val matchedAsset = targetExtensions.firstNotNullOfOrNull { ext ->
        val normalizedExt = ext.lowercase()
        dto.assets.firstOrNull { asset ->
            asset.name.lowercase().endsWith(normalizedExt) && asset.browserDownloadUrl.isNotBlank()
        }
    }?.let { asset ->
        ReleaseAsset(
            name = asset.name,
            downloadUrl = asset.browserDownloadUrl,
            sizeBytes = asset.size,
        )
    }

    return AppUpdateInfo(
        version = remoteVersion,
        tagName = dto.tagName,
        releaseUrl = dto.htmlUrl.ifBlank {
            "https://github.com/$repoOwner/$repoName/releases/latest"
        },
        releaseNotes = dto.body?.trim().orEmpty(),
        asset = matchedAsset,
    )
}

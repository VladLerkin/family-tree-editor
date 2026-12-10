package com.family.tree.android.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.family.tree.core.update.AppUpdateInfo
import com.family.tree.core.update.AppUpdateInstaller
import com.family.tree.core.update.UpdateInstallAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URI

class AndroidAppUpdateInstaller(
    private val context: Context,
) : AppUpdateInstaller {

    override val platformLabel: String = "Android"
    override val targetAssetExtensions: List<String> = listOf(".apk")
    override val installAction: UpdateInstallAction = UpdateInstallAction.ANDROID_APK

    override suspend fun fetchLatestReleaseJson(apiUrl: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = openConnectionFollowingRedirects(apiUrl, accept = "application/vnd.github+json")
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        error("GitHub API returned HTTP $code")
                    }
                    conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } finally {
                    conn.disconnect()
                }
            }
        }

    override suspend fun downloadAndInstall(
        info: AppUpdateInfo,
        onProgress: (Float?) -> Unit,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val asset = info.asset
                ?: error("No APK asset found in release ${info.tagName}. Please open GitHub Releases manually.")

            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val safeName = File(asset.name).name
            val apkFile = File(updatesDir, safeName)

            if (!apkFile.exists() || (asset.sizeBytes > 0L && apkFile.length() != asset.sizeBytes)) {
                // Clean up older cached APKs
                updatesDir.listFiles()?.forEach { old ->
                    if (old.isFile && old.name != safeName) old.delete()
                }
                val tmpFile = File(updatesDir, "$safeName.part")
                downloadFile(asset.downloadUrl, tmpFile, asset.sizeBytes, onProgress)
                if (apkFile.exists()) apkFile.delete()
                if (!tmpFile.renameTo(apkFile)) {
                    tmpFile.copyTo(apkFile, overwrite = true)
                    tmpFile.delete()
                }
            } else {
                onProgress(1f)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                val settingsIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(settingsIntent)
                return@runCatching "APK downloaded. Allow installing unknown apps for Family Tree Editor and tap Install again."
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile,
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            "Android installer launched. Confirm the update in the system dialog."
        }
    }

    private fun downloadFile(
        url: String,
        dest: File,
        expectedSize: Long,
        onProgress: (Float?) -> Unit,
    ) {
        val conn = openConnectionFollowingRedirects(url, accept = "application/octet-stream")
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                error("Failed to download APK (HTTP $code)")
            }
            val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: expectedSize.takeIf { it > 0L }
            var downloaded = 0L
            onProgress(if (totalBytes != null) 0f else null)
            conn.inputStream.use { input ->
                FileOutputStream(dest).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes != null) {
                            onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun openConnectionFollowingRedirects(url: String, accept: String): HttpURLConnection {
        var currentUrl = url
        repeat(6) {
            val conn = (URI(currentUrl).toURL().openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 60_000
                setRequestProperty("User-Agent", "FamilyTreeEditor-Updater")
                setRequestProperty("Accept", accept)
            }
            val code = conn.responseCode
            if (code in setOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) error("Empty redirect while downloading APK")
                currentUrl = URI(currentUrl).resolve(location).toString()
            } else {
                return conn
            }
        }
        error("Too many redirects while downloading APK")
    }
}

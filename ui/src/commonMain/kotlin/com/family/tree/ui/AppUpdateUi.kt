package com.family.tree.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.family.tree.core.update.AppUpdateInfo
import com.family.tree.core.update.UpdateInstallAction
import com.family.tree.core.update.UpdateState

data class AppUpdateController(
    val state: UpdateState = UpdateState.Idle,
    val canCheckUpdates: Boolean = false,
    val onCheckUpdates: () -> Unit = {},
    val onOpenUpdateDialog: () -> Unit = {},
)

val LocalAppUpdateController = staticCompositionLocalOf { AppUpdateController() }

fun UpdateInstallAction.buttonLabel(): String = when (this) {
    UpdateInstallAction.MACOS_DMG -> "Download & Open .dmg"
    UpdateInstallAction.WINDOWS_MSI -> "Download & Install .msi"
    UpdateInstallAction.LINUX_DEB -> "Download .deb"
    UpdateInstallAction.ANDROID_APK -> "Download & Install APK"
}

@Composable
fun AppUpdateChip(
    modifier: Modifier = Modifier,
) {
    val controller = LocalAppUpdateController.current
    val availableInfo = when (val st = controller.state) {
        is UpdateState.Available -> st.info
        is UpdateState.Downloading -> st.info
        is UpdateState.ReadyToInstall -> st.info
        is UpdateState.Error -> st.info
        else -> null
    } ?: return

    val label = when (val st = controller.state) {
        is UpdateState.Downloading -> {
            val pct = st.progress?.let { " ${(it * 100).toInt()}%" }.orEmpty()
            "Downloading$pct"
        }
        else -> "Update v${availableInfo.version}"
    }

    AssistChip(
        onClick = controller.onOpenUpdateDialog,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                Icons.Default.CloudDownload,
                contentDescription = "Update available",
                modifier = Modifier.size(18.dp),
            )
        },
        modifier = modifier.padding(end = 8.dp),
    )
}

@Composable
fun AppUpdateDialog(
    currentVersion: String,
    updateState: UpdateState,
    installAction: UpdateInstallAction,
    onInstall: (AppUpdateInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val info = when (updateState) {
        is UpdateState.Available -> updateState.info
        is UpdateState.Downloading -> updateState.info
        is UpdateState.ReadyToInstall -> updateState.info
        is UpdateState.Error -> updateState.info
        else -> null
    } ?: return

    val isDownloading = updateState is UpdateState.Downloading
    val assetSizeLabel = info.asset?.sizeBytes?.takeIf { it > 0L }?.let { bytes ->
        val tenths = (bytes * 10L) / (1024L * 1024L)
        " (${tenths / 10}.${tenths % 10} MB)"
    }.orEmpty()

    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        title = { Text("Update Available: v${info.version}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (currentVersion.isNotBlank()) {
                    Text(
                        "Current version: v$currentVersion → New version: v${info.version}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                info.asset?.let { asset ->
                    Text(
                        "File: ${asset.name}$assetSizeLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (info.releaseNotes.isNotBlank()) {
                    HorizontalDivider()
                    Text(
                        info.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                when (updateState) {
                    is UpdateState.Downloading -> {
                        val p = updateState.progress
                        if (p != null) {
                            LinearProgressIndicator(
                                progress = { p },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                "Downloading... ${(p * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text("Downloading...", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    is UpdateState.ReadyToInstall -> {
                        Text(
                            updateState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    is UpdateState.Error -> {
                        Text(
                            updateState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    else -> Unit
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onInstall(info) },
                enabled = !isDownloading,
            ) {
                Text(if (isDownloading) "Downloading..." else installAction.buttonLabel())
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = { try { uriHandler.openUri(info.releaseUrl) } catch (_: Throwable) {} },
                    enabled = !isDownloading,
                ) {
                    Text("GitHub")
                }
                TextButton(
                    onClick = onDismiss,
                    enabled = !isDownloading,
                ) {
                    Text("Later")
                }
            }
        },
    )
}

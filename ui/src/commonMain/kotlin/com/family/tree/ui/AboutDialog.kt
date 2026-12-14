package com.family.tree.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.family.tree.core.BuildConfig
import com.family.tree.core.update.UpdateState

const val APP_NAME = "Family Tree Editor"
const val AUTHOR_EMAIL = "domfindus@gmail.com"
const val GITHUB_URL = "https://github.com/VladLerkin/family-tree-editor"
const val DONATION_URL = "https://www.donationalerts.com/r/vladlerkin"

/**
 * Expect declaration for AboutDialog.
 * Desktop implementation shows a dialog with app info.
 * Other platforms can provide no-op implementations.
 */
@Composable
expect fun AboutDialog(onDismiss: () -> Unit)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutDialogContent(
    onDismiss: () -> Unit,
    onOpenEmail: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    showTitle: Boolean = true,
    showDismissButton: Boolean = true,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp)
) {
    val updateController = LocalAppUpdateController.current
    val updateState = updateController.state

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        if (showTitle) {
            Text(
                text = APP_NAME,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Version v${BuildConfig.APP_VERSION}",
                fontSize = 14.sp
            )

            if (updateController.canCheckUpdates) {
                val hasUpdate = updateState is UpdateState.Available ||
                    updateState is UpdateState.Downloading ||
                    updateState is UpdateState.ReadyToInstall
                TextButton(
                    onClick = {
                        if (hasUpdate) updateController.onOpenUpdateDialog()
                        else updateController.onCheckUpdates()
                    },
                    enabled = updateState !is UpdateState.Checking,
                ) {
                    Icon(
                        Icons.Default.CloudDownload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when (updateState) {
                            is UpdateState.Checking -> "Checking..."
                            is UpdateState.Available -> "Update to v${updateState.info.version}"
                            is UpdateState.Downloading -> "Downloading..."
                            is UpdateState.ReadyToInstall -> "Install v${updateState.info.version}"
                            else -> "Check for Updates"
                        },
                        fontSize = 13.sp,
                    )
                }
            }
        }

        when (updateState) {
            is UpdateState.UpToDate -> {
                Text(
                    text = "You're up to date (v${updateState.currentVersion})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            is UpdateState.Error -> {
                Text(
                    text = updateState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            else -> Unit
        }

        Text(
            text = "This program is free software.",
            fontSize = 14.sp
        )

        FlowRow(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Author: ",
                fontSize = 14.sp
            )
            TextButton(
                onClick = { onOpenEmail(AUTHOR_EMAIL) },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = AUTHOR_EMAIL,
                    fontSize = 14.sp
                )
            }
        }

        FlowRow(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "The source code is available on ",
                fontSize = 14.sp
            )
            TextButton(
                onClick = { onOpenUrl(GITHUB_URL) },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "GitHub",
                    fontSize = 14.sp
                )
            }
        }

        Text(
            text = "Please send all comments and feedback to the email above.",
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedButton(
            onClick = { onOpenUrl(DONATION_URL) }
        ) {
            Icon(
                Icons.Default.Favorite,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color(0xFFF57507)
            )
            Spacer(Modifier.width(6.dp))
            Text("Support the Project")
        }

        if (showDismissButton) {
            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(onClick = onDismiss) {
                    Text("OK")
                }
            }
        }
    }
}

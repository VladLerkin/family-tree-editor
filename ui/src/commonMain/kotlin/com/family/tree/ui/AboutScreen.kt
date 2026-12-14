package com.family.tree.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.family.tree.core.BuildConfig
import com.family.tree.core.update.UpdateState

class AboutScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val updateController = LocalAppUpdateController.current
        val updateState = updateController.state
        val uriHandler = LocalUriHandler.current
        
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("About Family Tree Editor") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Family Tree Editor",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Version v${BuildConfig.APP_VERSION}",
                        fontSize = 16.sp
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
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when (updateState) {
                                    is UpdateState.Checking -> "Checking..."
                                    is UpdateState.Available -> "Update to v${updateState.info.version}"
                                    is UpdateState.Downloading -> "Downloading..."
                                    is UpdateState.ReadyToInstall -> "Install v${updateState.info.version}"
                                    else -> "Check for Updates"
                                }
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
                    fontSize = 16.sp
                )
                
                Text(
                    text = "Built with Kotlin Multiplatform and Compose Multiplatform for Android, Desktop, iOS, and Web.",
                    fontSize = 16.sp
                )
                
                Text(
                    text = "Source code is available on GitHub:\nhttps://github.com/VladLerkin/family-tree-editor",
                    fontSize = 16.sp
                )
                
                Text(
                    text = "Author: domfindus@gmail.com",
                    fontSize = 16.sp
                )

                OutlinedButton(
                    onClick = { uriHandler.openUri(DONATION_URL) }
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color(0xFFF57507)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Support the Project")
                }
            }
        }
    }
}

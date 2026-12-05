package com.flipnlearn.ai

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.flipnlearn.ai.data.FlashcardStore
import com.flipnlearn.ai.model.Deck
import com.flipnlearn.ai.ui.DeckStudyScreen
import com.flipnlearn.ai.ui.MainScreen
import com.flipnlearn.ai.ui.theme.FlipNLearnTheme
import com.flipnlearn.ai.update.GitHubUpdater
import com.flipnlearn.ai.update.ReleaseInfo
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FlipNLearnTheme {
                val store = remember { FlashcardStore(applicationContext) }
                val scope = rememberCoroutineScope()
                var isCheckingUpdate by remember { mutableStateOf(false) }
                var availableRelease by remember { mutableStateOf<ReleaseInfo?>(null) }
                var isDownloading by remember { mutableStateOf(false) }
                var downloadProgress by remember { mutableFloatStateOf(0f) }
                var activeDeck by remember { mutableStateOf<Deck?>(null) }

                fun checkUpdates(showUpToDateToast: Boolean) {
                    if (isCheckingUpdate) return
                    scope.launch {
                        isCheckingUpdate = true
                        val release = runCatching { GitHubUpdater.checkForUpdate() }.getOrNull()
                        isCheckingUpdate = false
                        if (release != null) {
                            availableRelease = release
                        } else if (showUpToDateToast) {
                            Toast.makeText(
                                this@MainActivity,
                                "You're on the latest version (${BuildConfig.VERSION_NAME})",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    checkUpdates(showUpToDateToast = false)
                }

                val currentDeck = activeDeck
                if (currentDeck != null) {
                    DeckStudyScreen(
                        deck = currentDeck,
                        onBack = { activeDeck = null }
                    )
                } else {
                    MainScreen(
                        store = store,
                        isCheckingUpdate = isCheckingUpdate,
                        onCheckForUpdates = { checkUpdates(showUpToDateToast = true) },
                        onOpenDeck = { deck -> activeDeck = deck }
                    )
                }

                availableRelease?.let { release ->
                    AlertDialog(
                        shape = RectangleShape,
                        onDismissRequest = {
                            if (!isDownloading) availableRelease = null
                        },
                        title = { Text("Update Available (v${release.versionName})") },
                        text = {
                            Column {
                                Text(
                                    text = release.releaseNotes,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (isDownloading) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LinearProgressIndicator(
                                        progress = { downloadProgress },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                enabled = !isDownloading,
                                onClick = {
                                    if (!GitHubUpdater.canInstallPackages(this@MainActivity)) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Allow installing unknown apps, then tap Update again.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        GitHubUpdater.openInstallPermissionSettings(this@MainActivity)
                                        return@TextButton
                                    }

                                    scope.launch {
                                        isDownloading = true
                                        downloadProgress = 0f
                                        val result = runCatching {
                                            GitHubUpdater.downloadApk(
                                                context = this@MainActivity,
                                                downloadUrl = release.downloadUrl,
                                                onProgress = { downloadProgress = it }
                                            )
                                        }
                                        isDownloading = false
                                        result.onSuccess { apkFile ->
                                            availableRelease = null
                                            GitHubUpdater.installApk(this@MainActivity, apkFile)
                                        }.onFailure { err ->
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Download failed: ${err.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            ) {
                                Text(if (isDownloading) "Downloading..." else "Update")
                            }
                        },
                        dismissButton = {
                            if (!isDownloading) {
                                TextButton(onClick = { availableRelease = null }) {
                                    Text("Later")
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

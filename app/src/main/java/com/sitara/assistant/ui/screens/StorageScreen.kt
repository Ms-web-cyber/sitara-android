package com.sitara.assistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.ui.components.GhostButton
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.SitaraDivider
import com.sitara.assistant.ui.components.SitaraHeader
import com.sitara.assistant.ui.components.SitaraOrb
import com.sitara.assistant.ui.components.OrbState
import com.sitara.assistant.ui.components.StatusPill
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel
import kotlinx.coroutines.delay

@Composable
fun StorageScreen(vm: SitaraViewModel, nav: NavController) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val audit by vm.auditEvents.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current
    var databaseBytes by remember { mutableStateOf(0L) }
    var cacheBytes by remember { mutableStateOf(0L) }
    var refreshTick by remember { mutableStateOf(0) }

    LaunchedEffect(refreshTick) {
        runCatching { vm.storageBytes() }.onSuccess { (db, cache) ->
            databaseBytes = db
            cacheBytes = cache
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SitaraHeader(
            title = "Storage",
            subtitle = "Local database aur cache.",
            onBack = { nav.popBackStack() }
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PixelCard(modifier = Modifier.fillMaxWidth(), glow = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Storage,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.width(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Sitara database",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "sitara.db · Room · WAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = SitaraInk3
                        )
                    }
                    StatusPill("local", accent)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StorageStat(formatBytes(databaseBytes), "database", Modifier.weight(1f))
                    StorageStat(formatBytes(cacheBytes), "cache + files", Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StorageStat("${conversations.size}", "chats", Modifier.weight(1f))
                    StorageStat("${memories.size}", "memories", Modifier.weight(1f))
                    StorageStat("${audit.size}", "audit events", Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { refreshTick++ }) {
                    Text("REFRESH", style = MaterialTheme.typography.labelSmall)
                }
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Cache & temp files", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Sirf temporary cache clear hota hai. Chats, memory aur attached files safe rehte hain.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                GhostButton("Clear cache", onClick = {
                    vm.clearCacheFiles {
                        cacheBytes = 0
                        refreshTick++
                    }
                })
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Danger zone", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Sab local data delete karne ke liye Privacy & data kholo. Wahan typed confirmation hai.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                GhostButton("Open Privacy & data", onClick = { nav.navigate("privacy") })
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SitaraOrb(
                        state = OrbState.SLEEPING,
                        modifier = Modifier.size(46.dp),
                        style = settings.orbStyle,
                        intensity = 0.7f,
                        animate = !settings.reduceMotion
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Sitara has no cloud storage. Backups follow Android's rules — if you enable device backup, the database may be included in your encrypted Google backup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StorageStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            color = LocalSitaraAccent.current
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = SitaraInk3
        )
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> "%.1f MB".format(bytes / (1024f * 1024f))
    bytes >= 1024L -> "%.0f KB".format(bytes / 1024f)
    else -> "$bytes B"
}

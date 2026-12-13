package com.sitara.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.BuildConfig
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SectionLabel
import com.sitara.assistant.ui.components.SettingRow
import com.sitara.assistant.ui.components.SitaraDivider
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel

@Composable
fun SettingsScreen(vm: SitaraViewModel, nav: NavController) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val providers by vm.providers.collectAsStateWithLifecycle()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current
    val defaultProvider = providers.firstOrNull { it.isDefault } ?: providers.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "SETTINGS",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "Sab kuch tumhare control me.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        item {
            PixelCard(glow = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(PixelShape(10.dp))
                            .background(accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            settings.assistantName.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = accent
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            settings.assistantName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            if (settings.userName.isBlank()) "Local-first companion"
                            else "Companion of ${settings.userName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SitaraInk3
                        )
                    }
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (defaultProvider == null) MaterialTheme.colorScheme.error else accent)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    if (defaultProvider == null) {
                        "Abhi koi AI provider nahi hai — chat kaam nahi karegi."
                    } else {
                        "${defaultProvider.name} · ${defaultProvider.model}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStat("${memories.size}", "memories", Modifier.weight(1f))
                    MiniStat("${providers.size}", "providers", Modifier.weight(1f))
                    MiniStat(
                        if (settings.allowBackgroundAgents) "on" else "off",
                        "agents",
                        Modifier.weight(1f)
                    )
                }
            }
        }

        item { SectionLabel("Intelligence", Modifier.padding(top = 10.dp, start = 4.dp)) }
        item {
            PixelCard {
                SettingRow(
                    icon = Icons.Filled.Storage,
                    title = "Models & providers",
                    subtitle = "OpenAI, OpenRouter, Groq, Gemini, Ollama, LM Studio, custom",
                    onClick = { nav.navigate("providers") }
                )
                SitaraDivider()
                SettingRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Abilities",
                    subtitle = "Skills, agents, MCP handshakes aur routines",
                    onClick = { nav.navigate("abilities") }
                )
                SitaraDivider()
                SettingRow(
                    icon = Icons.Filled.Mic,
                    title = "Voice",
                    subtitle = "Sunna, bolna, speech rate aur pitch",
                    onClick = { nav.navigate("voice") }
                )
            }
        }

        item { SectionLabel("Trust", Modifier.padding(top = 10.dp, start = 4.dp)) }
        item {
            PixelCard {
                SettingRow(
                    icon = Icons.Filled.Security,
                    title = "Safety & permissions",
                    subtitle = "Network, background agents, global pause, audit log",
                    onClick = { nav.navigate("safety") }
                )
                SitaraDivider()
                SettingRow(
                    icon = Icons.Filled.Psychology,
                    title = "Privacy & data",
                    subtitle = "Memory, export, diagnostics, delete everything",
                    onClick = { nav.navigate("privacy") }
                )
                SitaraDivider()
                SettingRow(
                    icon = Icons.Filled.Storage,
                    title = "Storage",
                    subtitle = "Local database, cache aur attachment files",
                    onClick = { nav.navigate("storage") }
                )
            }
        }

        item { SectionLabel("App", Modifier.padding(top = 10.dp, start = 4.dp)) }
        item {
            PixelCard {
                SettingRow(
                    icon = Icons.Filled.Palette,
                    title = "Appearance",
                    subtitle = "Theme, accent, tumhara naam aur companion ka naam",
                    onClick = { nav.navigate("appearance") }
                )
                SitaraDivider()
                SettingRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Companion",
                    subtitle = "Orb style, size, glow aur reduce motion",
                    onClick = { nav.navigate("companion") }
                )
                SitaraDivider()
                SettingRow(
                    icon = Icons.Filled.Info,
                    title = "About Sitara",
                    subtitle = "Version ${BuildConfig.VERSION_NAME} · AGPL-3.0",
                    onClick = { nav.navigate("about") }
                )
            }
        }

        item {
            Text(
                "Sitara v${BuildConfig.VERSION_NAME} · independent reimplementation inspired by Roamies",
                style = MaterialTheme.typography.labelSmall,
                color = SitaraInk3,
                modifier = Modifier.padding(vertical = 18.dp)
            )
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(PixelShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            value.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = LocalSitaraAccent.current
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = SitaraInk3
        )
    }
}

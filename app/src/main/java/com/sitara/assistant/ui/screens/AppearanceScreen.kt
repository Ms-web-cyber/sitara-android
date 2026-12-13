package com.sitara.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.ui.components.AccentButton
import com.sitara.assistant.ui.components.GhostButton
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SitaraDivider
import com.sitara.assistant.ui.components.SitaraField
import com.sitara.assistant.ui.components.SitaraHeader
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel

private data class AccentChoice(val id: String, val label: String, val color: Color, val note: String)

private val accents = listOf(
    AccentChoice("mint", "Mint", Color(0xFF78FFE2), "Roamies classic"),
    AccentChoice("ice", "Ice", Color(0xFF9FD8FF), "Cool briefing"),
    AccentChoice("amber", "Amber", Color(0xFFFFD28A), "Warm archive"),
    AccentChoice("rose", "Rose", Color(0xFFFFB4C8), "Soft signal")
)

@Composable
fun AppearanceScreen(vm: SitaraViewModel, nav: NavController) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current
    var userName by rememberSaveable(settings.userName) { mutableStateOf(settings.userName) }
    var assistantName by rememberSaveable(settings.assistantName) {
        mutableStateOf(settings.assistantName)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SitaraHeader(
            title = "Appearance",
            subtitle = "Rang, naam aur andaaz.",
            onBack = { nav.popBackStack() }
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PixelCard(
                modifier = Modifier.fillMaxWidth(),
                glow = true
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(PixelShape(12.dp))
                            .background(accent.copy(alpha = 0.14f))
                            .border(1.dp, accent.copy(alpha = 0.6f), PixelShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            settings.assistantName.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = accent
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "SITARA",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            if (settings.userName.isBlank()) "Personal companion"
                            else "For ${settings.userName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SitaraInk3
                        )
                    }
                    Text(
                        "v1.0",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Theme", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "dark" to "Dark",
                        "light" to "Light",
                        "system" to "System"
                    ).forEach { (id, label) ->
                        ChoiceChip(
                            label = label,
                            selected = settings.themeMode == id,
                            accent = accent,
                            onClick = { vm.updateSettings { it.copy(themeMode = id) } }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Dark deep-teal hi Sitara ka ghar hai. Light theme readable adaptation hai, par LED glow kam lagta hai.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3
                )
                SitaraDivider()
                Text("Accent", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    accents.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { choice ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(PixelShape(8.dp))
                                        .background(
                                            if (settings.accent == choice.id) {
                                                choice.color.copy(alpha = 0.12f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (settings.accent == choice.id) {
                                                choice.color.copy(alpha = 0.7f)
                                            } else {
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                            },
                                            PixelShape(8.dp)
                                        )
                                        .clickable {
                                            vm.updateSettings { it.copy(accent = choice.id) }
                                        }
                                        .padding(horizontal = 9.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier
                                            .size(14.dp)
                                            .clip(PixelShape(4.dp))
                                            .background(choice.color)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            choice.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            choice.note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SitaraInk3
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Naam", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                SitaraField(
                    value = userName,
                    onValueChange = { userName = it.take(40) },
                    label = "Tumhara naam"
                )
                Spacer(Modifier.height(8.dp))
                SitaraField(
                    value = assistantName,
                    onValueChange = { assistantName = it.take(24) },
                    label = "Companion ka naam"
                )
                Spacer(Modifier.height(10.dp))
                AccentButton(
                    "Save names",
                    onClick = {
                        vm.updateSettings {
                            it.copy(
                                userName = userName.trim(),
                                assistantName = assistantName.ifBlank { "Sitara" }
                            )
                        }
                    },
                    enabled = assistantName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Companion look", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Orb style, size aur glow Companion screen par set hote hain.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                GhostButton("Open Companion", { nav.navigate("companion") })
                SitaraDivider()
                GhostButton("Reset look to defaults", onClick = {
                    vm.updateSettings {
                        it.copy(
                            accent = "mint",
                            themeMode = "dark",
                            orbStyle = "orb",
                            orbSize = 1f,
                            animation = 1f,
                            reduceMotion = false
                        )
                    }
                })
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(PixelShape(6.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant)
            .border(
                1.dp,
                if (selected) accent else MaterialTheme.colorScheme.outline,
                PixelShape(6.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

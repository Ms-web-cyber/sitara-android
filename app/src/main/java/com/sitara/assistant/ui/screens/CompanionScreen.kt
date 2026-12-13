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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.ui.components.OrbState
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SitaraDivider
import com.sitara.assistant.ui.components.SitaraHeader
import com.sitara.assistant.ui.components.SitaraOrb
import com.sitara.assistant.ui.components.ToggleRow
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel

private data class OrbOption(val id: String, val label: String, val note: String)

private val orbOptions = listOf(
    OrbOption("orb", "Dot sphere", "Roamies-style LED globe"),
    OrbOption("pixel", "Pixel face", "Retro companion, 1-bit mood"),
    OrbOption("ring", "Rings", "Orbit rings, calm and sparse")
)

@Composable
fun CompanionScreen(vm: SitaraViewModel, nav: NavController) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SitaraHeader(
            title = "Companion",
            subtitle = "Uska chehra tumhare hisaab se.",
            onBack = { nav.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(PixelShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        PixelShape(14.dp)
                    )
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                SitaraOrb(
                    state = OrbState.IDLE,
                    modifier = Modifier.size((190f * settings.orbSize).dp),
                    style = settings.orbStyle,
                    intensity = settings.animation,
                    animate = !settings.reduceMotion
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "PREVIEW · ${settings.orbStyle.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = SitaraInk3
            )
            Spacer(Modifier.height(18.dp))

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Look", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                orbOptions.forEach { option ->
                    val selected = settings.orbStyle == option.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(PixelShape(8.dp))
                            .background(
                                if (selected) accent.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                            )
                            .border(
                                1.dp,
                                if (selected) accent.copy(alpha = 0.6f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                PixelShape(8.dp)
                            )
                            .clickable {
                                vm.updateSettings { it.copy(orbStyle = option.id) }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(PixelShape(4.dp))
                                .background(
                                    if (selected) accent
                                    else MaterialTheme.colorScheme.outline
                                )
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                option.label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                option.note,
                                style = MaterialTheme.typography.labelSmall,
                                color = SitaraInk3
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Presence", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Size · ${(settings.orbSize * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = settings.orbSize,
                    onValueChange = { size ->
                        vm.updateSettings { it.copy(orbSize = size.coerceIn(0.6f, 1.4f)) }
                    },
                    valueRange = 0.6f..1.4f,
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline
                    )
                )
                Text(
                    "Glow · ${(settings.animation * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = settings.animation,
                    onValueChange = { value ->
                        vm.updateSettings { it.copy(animation = value.coerceIn(0.3f, 1.4f)) }
                    },
                    valueRange = 0.3f..1.4f,
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline
                    )
                )
                SitaraDivider()
                ToggleRow(
                    title = "Reduce motion",
                    subtitle = "Orb dheema ho jata hai. Battery aur motion sensitivity dono ke liye behtar.",
                    checked = settings.reduceMotion,
                    onCheckedChange = { on ->
                        vm.updateSettings { it.copy(reduceMotion = on) }
                    }
                )
            }

            Spacer(Modifier.height(12.dp))
            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Mood colours", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Companion ka rang accent se aata hai. Appearance me mint, ice, amber ya rose chuno.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "mint" to "Mint",
                        "ice" to "Ice",
                        "amber" to "Amber",
                        "rose" to "Rose"
                    ).forEach { (id, label) ->
                        AccentDot(
                            id = id,
                            label = label,
                            selected = settings.accent == id,
                            onClick = { vm.updateSettings { it.copy(accent = id) } }
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AccentDot(
    id: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = when (id) {
        "ice" -> androidx.compose.ui.graphics.Color(0xFF9FD8FF)
        "amber" -> androidx.compose.ui.graphics.Color(0xFFFFD28A)
        "rose" -> androidx.compose.ui.graphics.Color(0xFFFFB4C8)
        else -> androidx.compose.ui.graphics.Color(0xFF78FFE2)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(PixelShape(6.dp))
            .clickable(onClick = onClick)
            .padding(3.dp)
    ) {
        Box(
            Modifier
                .size(if (selected) 30.dp else 24.dp)
                .clip(PixelShape(6.dp))
                .background(color)
                .border(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.outline,
                    PixelShape(6.dp)
                )
        )
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) LocalSitaraAccent.current else SitaraInk3
        )
    }
}

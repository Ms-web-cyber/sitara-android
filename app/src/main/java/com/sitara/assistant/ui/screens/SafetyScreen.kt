package com.sitara.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.data.db.AuditEntity
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SectionLabel
import com.sitara.assistant.ui.components.SitaraDivider
import com.sitara.assistant.ui.components.SitaraHeader
import com.sitara.assistant.ui.components.StatusPill
import com.sitara.assistant.ui.components.ToggleRow
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SafetyScreen(vm: SitaraViewModel, nav: NavController) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val audit by vm.auditEvents.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current
    var clearOpen by remember { mutableStateOf(false) }
    var pauseOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            SitaraHeader(
                title = "Safety",
                subtitle = "Powers tumhare haath me. Defaults sabse safe hain.",
                onBack = { nav.popBackStack() }
            )
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                PixelCard(glow = true, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Security,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Global pause",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (settings.agentsPaused) {
                                    "Sab background kaam ruka hua hai."
                                } else {
                                    "Sab background kaam chal sakta hai."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        androidx.compose.material3.Switch(
                            checked = settings.agentsPaused,
                            onCheckedChange = { pause ->
                                if (pause) pauseOpen = true
                                else vm.updateSettings { it.copy(agentsPaused = false) }
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                SectionLabel("Permissions", Modifier.padding(start = 4.dp, bottom = 6.dp))
                PixelCard(modifier = Modifier.fillMaxWidth()) {
                    ToggleRow(
                        title = "Network integrations",
                        subtitle = "MCP handshake tests aur remote endpoints. Default off.",
                        checked = settings.allowNetworkIntegrations,
                        onCheckedChange = { on ->
                            vm.updateSettings { it.copy(allowNetworkIntegrations = on) }
                        }
                    )
                    SitaraDivider()
                    ToggleRow(
                        title = "Background agents",
                        subtitle = "Prompt ko background me chala kar result laana. Phone ke apps/files touch nahi hote.",
                        checked = settings.allowBackgroundAgents,
                        onCheckedChange = { on ->
                            vm.updateSettings { it.copy(allowBackgroundAgents = on) }
                        }
                    )
                    SitaraDivider()
                    ToggleRow(
                        title = "Remote skill install",
                        subtitle = "Version 1 me nahi hai. Toggle abhi sirf preference yaad rakhta hai — koi remote code download ya run nahi hota.",
                        checked = settings.allowRemoteSkills,
                        enabled = false,
                        onCheckedChange = { }
                    )
                }
                Spacer(Modifier.height(12.dp))
                PixelCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Kya Sitara nahi karti", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    BulletLine("Kisi dusri app ko open, type ya control nahi karti.")
                    BulletLine("Phone ki files ko bina tumhare attach kiye nahi padhti.")
                    BulletLine("Shell commands, scripts ya downloaded code run nahi karti.")
                    BulletLine("MCP tools ko call nahi karti — v1 me sirf handshake test hai.")
                    BulletLine("Payment, OTP ya passwords kabhi nahi maangti; inhe memory me na daalo.")
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel("Audit log", Modifier.weight(1f))
                    TextButton(onClick = { clearOpen = true }, enabled = audit.isNotEmpty()) {
                        Text("CLEAR", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text(
                    "Har sensitive action yahan dikhta hai — local database me, sirf is phone par.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3
                )
            }
        }

        if (audit.isEmpty()) {
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    PixelCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Abhi koi audit event nahi. Chat, reminders ya agent chalane par entries aayengi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(audit, key = { it.id }) { event ->
                Column(Modifier.padding(horizontal = 16.dp, vertical = 3.dp)) {
                    AuditRow(event)
                }
            }
        }
    }

    if (clearOpen) {
        AlertDialog(
            onDismissRequest = { clearOpen = false },
            title = { Text("Clear audit log?") },
            text = { Text("History delete ho jayegi. Aage ke actions phir record honge.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearAuditLog()
                    clearOpen = false
                }) { Text("Clear", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { clearOpen = false }) { Text("Cancel") }
            }
        )
    }

    if (pauseOpen) {
        AlertDialog(
            onDismissRequest = { pauseOpen = false },
            title = { Text("Pause everything?") },
            text = { Text("Background agents aur routines agle resume tak nahi chalenge. Chal rahe kaam cancel nahi honge — unhe alag se roko.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.updateSettings { it.copy(agentsPaused = true) }
                    pauseOpen = false
                }) { Text("Pause") }
            },
            dismissButton = {
                TextButton(onClick = { pauseOpen = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun BulletLine(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .padding(top = 7.dp)
                .size(4.dp)
                .clip(CircleShape)
                .background(LocalSitaraAccent.current)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AuditRow(event: AuditEntity) {
    val accent = LocalSitaraAccent.current
    val color = when (event.decision) {
        "deny" -> MaterialTheme.colorScheme.error
        "allow" -> accent
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PixelShape(8.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), PixelShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(event.decision, color)
            Spacer(Modifier.width(8.dp))
            Text(
                event.action,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                SimpleDateFormat("d MMM HH:mm", Locale.getDefault()).format(Date(event.at)),
                style = MaterialTheme.typography.labelSmall,
                color = SitaraInk3
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            "${event.actor} · ${event.outcome}" +
                if (event.detail.isNotBlank()) " · ${event.detail}" else "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

package com.sitara.assistant.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.ui.components.AccentButton
import com.sitara.assistant.ui.components.GhostButton
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SitaraDivider
import com.sitara.assistant.ui.components.SitaraHeader
import com.sitara.assistant.ui.components.ToggleRow
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel
import kotlinx.coroutines.launch

@Composable
fun PrivacyScreen(vm: SitaraViewModel, nav: NavController) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current
    var deleteOpen by remember { mutableStateOf(false) }
    var confirmText by remember { mutableStateOf("") }
    var diagnostics by remember { mutableStateOf<String?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            vm.exportTo(uri) { ok ->
                Toast.makeText(
                    context,
                    if (ok) "Export ready. Secrets include nahi hain." else "Export fail hua.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            SitaraHeader(
                title = "Privacy & data",
                subtitle = "Tumhara data tumhare phone par.",
                onBack = { nav.popBackStack() }
            )
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PixelCard(modifier = Modifier.fillMaxWidth()) {
                    ToggleRow(
                        title = "Memory",
                        subtitle = if (settings.memoryEnabled) {
                            "Facts chat prompt me jate hain. ${memories.size} items saved."
                        } else {
                            "Paused — koi memory prompt me nahi jayegi, par saved items safe hain."
                        },
                        checked = settings.memoryEnabled,
                        onCheckedChange = { on ->
                            vm.updateSettings { it.copy(memoryEnabled = on) }
                        }
                    )
                    SitaraDivider()
                    GhostButton(
                        "Open memory (${memories.size})",
                        onClick = { nav.navigate("memory") }
                    )
                }

                PixelCard(modifier = Modifier.fillMaxWidth()) {
                    Text("What stays here", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Line("Chats, memory, reminders, routines, skills, agent tasks", true)
                    Line("Provider names, base URLs aur models", true)
                    Line("API keys and MCP tokens (encrypted, Android Keystore)", true)
                    Line("Audit log of sensitive actions", true)
                    Line("Message content, keys or tokens in exports", false)
                    Line("Anything sent to a Sitara server (koi server hai hi nahi)", false)
                }

                PixelCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Take it with you", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Export me chats, memory, reminders, routines, provider metadata, skills aur connection URLs jate hain. Keys aur tokens kabhi nahi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentButton(
                            "Export JSON",
                            onClick = { exportLauncher.launch("sitara-export.json") },
                            icon = Icons.Filled.Download,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            scope.launch {
                                val text = vm.diagnostics()
                                diagnostics = text
                                clipboard.setText(AnnotatedString(text))
                                Toast.makeText(context, "Diagnostics copied.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("COPY DIAGNOSTICS", style = MaterialTheme.typography.labelSmall)
                    }
                    if (diagnostics != null) {
                        Text(
                            diagnostics.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = SitaraInk3
                        )
                    }
                }

                PixelCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Filled.MonitorHeart,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Diagnostics me counts, version aur settings flags hote hain. Message bodies, keys, tokens aur personal data include nahi hote.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                PixelCard(
                    modifier = Modifier.fillMaxWidth(),
                    glow = false
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.DeleteForever,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Delete everything",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                "Chats, memory, reminders, routines, providers, keys, skills, connections, agents, audit, cache aur settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    GhostButton("DELETE ALL DATA", onClick = { deleteOpen = true })
                }
            }
        }
    }

    if (deleteOpen) {
        AlertDialog(
            onDismissRequest = {
                deleteOpen = false
                confirmText = ""
            },
            title = { Text("Delete everything?") },
            text = {
                Column {
                    Text(
                        "Ye undo nahi hota. Sab local data aur encrypted keys mit jayengi. Confirm karne ke liye DELETE likho.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = confirmText,
                        onValueChange = { confirmText = it },
                        label = { Text("Type DELETE") },
                        singleLine = true,
                        shape = PixelShape(8.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = confirmText == "DELETE",
                    onClick = {
                        vm.deleteEverything {
                            deleteOpen = false
                            confirmText = ""
                            nav.navigate("home") {
                                popUpTo("home") { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    }
                ) {
                    Text("Delete everything", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    deleteOpen = false
                    confirmText = ""
                }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun Line(text: String, stored: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .padding(top = 7.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(
                    if (stored) LocalSitaraAccent.current
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

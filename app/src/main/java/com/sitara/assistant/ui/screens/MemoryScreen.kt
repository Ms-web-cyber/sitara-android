package com.sitara.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sitara.assistant.data.db.MemoryEntity
import com.sitara.assistant.ui.components.EmptyState
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SitaraField
import com.sitara.assistant.ui.components.SectionLabel
import com.sitara.assistant.ui.components.SitaraDivider
import com.sitara.assistant.ui.components.ToggleRow
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel

@Composable
fun MemoryScreen(vm: SitaraViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current

    var query by rememberSaveable { mutableStateOf("") }
    var addOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<MemoryEntity?>(null) }
    var forgetAllOpen by remember { mutableStateOf(false) }
    var draftText by remember { mutableStateOf("") }
    var draftKind by remember { mutableStateOf("FACT") }

    val visible = memories
        .filter { query.isBlank() || it.text.contains(query, ignoreCase = true) }
        .sortedWith(compareByDescending<MemoryEntity> { it.pinned }.thenByDescending { it.createdAt })

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "MEMORY",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "Sirf is phone par. Tum dekh sakte ho, badal sakte ho, bhula sakte ho.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    draftText = ""
                    draftKind = "FACT"
                    addOpen = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add memory", tint = accent)
                }
            }
        }

        item {
            PixelCard {
                ToggleRow(
                    title = "Chat me memory use karo",
                    subtitle = if (settings.memoryEnabled) "Facts prompt me jaate hain, aur \"yaad rakho\" bolo to nayi memory save hoti hai."
                    else "Paused — koi memory prompt me nahi jayegi aur chat se nayi memory bhi save nahi hogi.",
                    checked = settings.memoryEnabled,
                    onCheckedChange = { on ->
                        vm.updateSettings { it.copy(memoryEnabled = on) }
                    }
                )
                SitaraDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${memories.size} items · ${memories.count { it.pinned }} pinned",
                        style = MaterialTheme.typography.labelSmall,
                        color = SitaraInk3,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { forgetAllOpen = true },
                        enabled = memories.isNotEmpty()
                    ) {
                        Text("FORGET ALL", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Memory search karo…", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = PixelShape(8.dp),
                textStyle = MaterialTheme.typography.bodyMedium
            )
        }

        if (visible.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Psychology,
                    title = if (memories.isEmpty()) "Abhi kuch yaad nahi" else "Kuch match nahi hua",
                    body = if (memories.isEmpty()) {
                        "Chat me bolo \"mera naam yaad rakho\" ya yahan manually add karo. Sensitive cheezein khud batao — Sitara apne aap nahi maanti."
                    } else {
                        "Search badal kar dekho, ya nayi memory add karo."
                    },
                    actionLabel = if (memories.isEmpty()) "Add a memory" else null,
                    onAction = {
                        draftText = ""
                        draftKind = "FACT"
                        addOpen = true
                    }
                )
            }
        }

        items(visible, key = { it.id }) { memory ->
            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(PixelShape(5.dp))
                            .background(accent.copy(alpha = 0.12f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            memory.kind,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = { vm.toggleMemoryPinned(memory.id, !memory.pinned) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Filled.PushPin,
                            contentDescription = if (memory.pinned) "Unpin" else "Pin",
                            tint = if (memory.pinned) accent else SitaraInk3,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            editing = memory
                            draftText = memory.text
                            draftKind = memory.kind
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Edit",
                            tint = SitaraInk3,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    IconButton(
                        onClick = { vm.deleteMemory(memory.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Forget",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    memory.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "from ${memory.source}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (addOpen || editing != null) {
        val isEdit = editing != null
        AlertDialog(
            onDismissRequest = {
                addOpen = false
                editing = null
            },
            title = { Text(if (isEdit) "Edit memory" else "Add memory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("FACT", "COMMITMENT", "PREFERENCE").forEach { kind ->
                            val selected = draftKind == kind
                            Box(
                                modifier = Modifier
                                    .clip(PixelShape(6.dp))
                                    .background(
                                        if (selected) accent.copy(alpha = 0.18f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) accent else MaterialTheme.colorScheme.outline,
                                        PixelShape(6.dp)
                                    )
                                    .clickable { draftKind = kind }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    kind,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("What should Sitara remember?") },
                        minLines = 3,
                        shape = PixelShape(8.dp)
                    )
                    Text(
                        "Yahan sirf wahi likho jo tum khud yaad rakhna chahte ho. Keys, passwords ya OTP kabhi nahi.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SitaraInk3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (draftText.isNotBlank()) {
                            if (isEdit) {
                                val current = editing
                                if (current != null) {
                                    vm.updateMemory(
                                        current.id, draftText, draftKind, current.pinned
                                    )
                                }
                            } else {
                                vm.addMemory(draftText, draftKind)
                            }
                        }
                        addOpen = false
                        editing = null
                    },
                    enabled = draftText.isNotBlank()
                ) { Text(if (isEdit) "Save" else "Add") }
            },
            dismissButton = {
                TextButton(onClick = {
                    addOpen = false
                    editing = null
                }) { Text("Cancel") }
            }
        )
    }

    if (forgetAllOpen) {
        AlertDialog(
            onDismissRequest = { forgetAllOpen = false },
            title = { Text("Forget everything?") },
            text = { Text("Saari memory permanently delete ho jayegi. Ye undo nahi hota.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.forgetAllMemories()
                    forgetAllOpen = false
                }) { Text("Forget all", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { forgetAllOpen = false }) { Text("Cancel") }
            }
        )
    }
}

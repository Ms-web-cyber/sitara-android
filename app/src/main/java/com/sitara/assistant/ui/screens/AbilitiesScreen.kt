package com.sitara.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.ui.components.AccentButton
import com.sitara.assistant.ui.components.EmptyState
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SectionLabel
import com.sitara.assistant.ui.components.StatusPill
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel

@Composable
fun AbilitiesScreen(vm: SitaraViewModel, nav: NavController) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val skills by vm.skills.collectAsStateWithLifecycle()
    val tasks by vm.agentTasks.collectAsStateWithLifecycle()
    val connections by vm.mcpConnections.collectAsStateWithLifecycle()
    val routines by vm.routines.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current

    var tab by rememberSaveable { mutableStateOf(0) }
    var addSkillOpen by remember { mutableStateOf(false) }
    var addAgentOpen by remember { mutableStateOf(false) }
    var addConnectionOpen by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "ABILITIES",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Skills, agents, connections aur routines.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = {
                when (tab) {
                    0 -> addSkillOpen = true
                    1 -> addAgentOpen = true
                    2 -> addConnectionOpen = true
                    else -> nav.navigate("routines")
                }
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Add", tint = accent)
            }
        }

        TabRow(
            selectedTabIndex = tab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = accent
        ) {
            listOf("SKILLS", "AGENTS", "LINKS", "ROUTINES").forEachIndexed { index, label ->
                Tab(
                    selected = tab == index,
                    onClick = { tab = index },
                    text = {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        when (tab) {
            0 -> SkillsTab(vm, skills, addSkillOpen, { addSkillOpen = it })
            1 -> AgentsTab(vm, tasks, addAgentOpen, { addAgentOpen = it }, nav)
            2 -> ConnectionsTab(vm, connections, settings.allowNetworkIntegrations, addConnectionOpen, { addConnectionOpen = it }, nav)
            else -> RoutinesSummaryTab(nav, routines.size, reminders.size, reminders.count { it.enabled })
        }
    }
}

@Composable
private fun SkillsTab(
    vm: SitaraViewModel,
    skills: List<com.sitara.assistant.data.db.SkillEntity>,
    addOpen: Boolean,
    setAddOpen: (Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PixelCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Skills sirf instruction packs hain — koi downloaded code nahi chalta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (skills.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Extension,
                    title = "Koi skill nahi",
                    body = "Ek skill ek reusable instruction pack hai, jaise \"email ko short likho\". Add karke on karo.",
                    actionLabel = "Add a skill",
                    onAction = { setAddOpen(true) }
                )
            }
        }
        items(skills, key = { it.id }) { skill ->
            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            skill.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (skill.description.isNotBlank()) {
                            Text(
                                skill.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = skill.enabled,
                        onCheckedChange = { vm.setSkillEnabled(skill, it) }
                    )
                    IconButton(onClick = { vm.deleteSkill(skill) }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Delete skill",
                            tint = SitaraInk3,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                if (skill.instructions.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        skill.instructions,
                        style = MaterialTheme.typography.bodySmall,
                        color = SitaraInk3,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (addOpen) {
        AlertDialog(
            onDismissRequest = { setAddOpen(false) },
            title = { Text("New skill") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        singleLine = true,
                        shape = PixelShape(8.dp)
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Short description") },
                        singleLine = true,
                        shape = PixelShape(8.dp)
                    )
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Instructions for Sitara") },
                        minLines = 4,
                        shape = PixelShape(8.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank() && instructions.isNotBlank(),
                    onClick = {
                        vm.addSkill(name, description, instructions)
                        name = ""
                        description = ""
                        instructions = ""
                        setAddOpen(false)
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { setAddOpen(false) }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AgentsTab(
    vm: SitaraViewModel,
    tasks: List<com.sitara.assistant.data.db.AgentTaskEntity>,
    addOpen: Boolean,
    setAddOpen: (Boolean) -> Unit,
    nav: NavController
) {
    val accent = LocalSitaraAccent.current
    var title by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PixelCard {
                Text(
                    "Background agent ek prompt ko chala kar result laata hai. Phone par koi app control, file edit ya shell nahi hota.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                vm.agentError?.let { error ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        error,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(10.dp))
                AccentButton("New agent task", { setAddOpen(true) }, icon = Icons.Filled.Add)
            }
        }
        if (tasks.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Koi agent task nahi",
                    body = "Ek task do — Sitara background me chalayegi aur output yahan dikhega. Safety me background agents on hone chahiye."
                )
            }
        }
        items(tasks, key = { it.id }) { task ->
            val color = when (task.status) {
                "DONE" -> accent
                "FAILED" -> MaterialTheme.colorScheme.error
                "CANCELLED" -> SitaraInk3
                "RUNNING" -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            PixelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        vm.openAgent(task.id)
                        nav.navigate("agent")
                    }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            task.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            task.output.ifBlank { task.prompt },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(task.status, color)
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = SitaraInk3)
                }
            }
        }
    }

    if (addOpen) {
        AlertDialog(
            onDismissRequest = { setAddOpen(false) },
            title = { Text("New agent task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task title") },
                        singleLine = true,
                        shape = PixelShape(8.dp)
                    )
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = { Text("What should the agent do?") },
                        minLines = 4,
                        shape = PixelShape(8.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = prompt.isNotBlank(),
                    onClick = {
                        vm.runAgent(title, prompt)
                        if (vm.agentError == null) {
                            setAddOpen(false)
                            nav.navigate("agent")
                        }
                    }
                ) { Text("Run") }
            },
            dismissButton = {
                TextButton(onClick = { setAddOpen(false) }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ConnectionsTab(
    vm: SitaraViewModel,
    connections: List<com.sitara.assistant.data.db.McpConnectionEntity>,
    networkAllowed: Boolean,
    addOpen: Boolean,
    setAddOpen: (Boolean) -> Unit,
    nav: NavController
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf("HTTP") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PixelCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Hub,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "MCP connections",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Version 1 me sirf handshake test hota hai. Tool calls nahi chalti — UI sach batati hai.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (!networkAllowed) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Network integrations default band hain. Pehle Safety me on karo.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(6.dp))
                    AccentButton("Open Safety", { nav.navigate("safety") })
                }
            }
        }
        if (connections.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Hub,
                    title = "Koi connection nahi",
                    body = "MCP server ka URL add karo, phir real handshake test chalao. Koi bhi data automatically nahi jata."
                )
            }
        }
        items(connections, key = { it.id }) { connection ->
            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(connection.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${connection.transport} · ${connection.url}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SitaraInk3,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { vm.deleteMcpConnection(connection) }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Delete connection",
                            tint = SitaraInk3,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    connection.lastStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (connection.lastStatus.startsWith("OK")) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (vm.mcpTestingId == connection.id) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Testing…", style = MaterialTheme.typography.labelSmall)
                    } else {
                        IconButton(
                            onClick = { vm.testMcpConnection(connection) },
                            enabled = networkAllowed
                        ) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = "Test handshake",
                                tint = if (networkAllowed) MaterialTheme.colorScheme.primary else SitaraInk3
                            )
                        }
                        TextButton(
                            onClick = { vm.testMcpConnection(connection) },
                            enabled = networkAllowed
                        ) {
                            Text("TEST HANDSHAKE", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (connection.enabled) "ON" else "OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = SitaraInk3
                    )
                    Switch(
                        checked = connection.enabled,
                        enabled = networkAllowed,
                        onCheckedChange = { vm.setMcpEnabled(connection, it) }
                    )
                }
            }
        }
    }

    if (addOpen) {
        AlertDialog(
            onDismissRequest = { setAddOpen(false) },
            title = { Text("New MCP connection") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        singleLine = true,
                        shape = PixelShape(8.dp)
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Server URL") },
                        singleLine = true,
                        placeholder = { Text("https://example.com/mcp") },
                        shape = PixelShape(8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("HTTP", "SSE").forEach { option ->
                            val selected = transport == option
                            Box(
                                modifier = Modifier
                                    .clip(PixelShape(6.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable { transport = option }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(option, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        label = { Text("Bearer token (optional)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = PixelShape(8.dp)
                    )
                    Text(
                        "Token Android Keystore se encrypt hoke save hota hai, export me nahi jata.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SitaraInk3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = url.isNotBlank() && networkAllowed,
                    onClick = {
                        vm.addMcpConnection(name, url, transport, token.ifBlank { null }) {
                            setAddOpen(false)
                        }
                        name = ""
                        url = ""
                        token = ""
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { setAddOpen(false) }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun RoutinesSummaryTab(
    nav: NavController,
    routineCount: Int,
    reminderCount: Int,
    activeReminders: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PixelCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Routines", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "$routineCount scheduled · $activeReminders/$reminderCount reminders active",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            AccentButton("Open routines & reminders", { nav.navigate("routines") })
        }
        PixelCard {
            Text("How it runs", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Routines WorkManager se chalte hain: network hone par, battery-friendly window me. Android 15 me minimum repeat 15 minutes hai. Exact alarms ke liye system permission chahiye.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

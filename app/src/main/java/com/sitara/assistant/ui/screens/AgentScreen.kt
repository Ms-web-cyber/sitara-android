package com.sitara.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.data.db.AgentEventEntity
import com.sitara.assistant.ui.components.EmptyState
import com.sitara.assistant.ui.components.MarkdownText
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SitaraDivider
import com.sitara.assistant.ui.components.SitaraHeader
import com.sitara.assistant.ui.components.StatusPill
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AgentScreen(vm: SitaraViewModel, nav: NavController) {
    val tasks by vm.agentTasks.collectAsStateWithLifecycle()
    val id = vm.activeAgentId
    val task = tasks.firstOrNull { it.id == id }
    val accent = LocalSitaraAccent.current
    var confirmDelete by remember { mutableStateOf(false) }

    val eventFlow = remember(id) {
        id?.let { vm.agentEvents(it) }
            ?: kotlinx.coroutines.flow.flowOf(emptyList<AgentEventEntity>())
    }
    val events by eventFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(Modifier.fillMaxSize()) {
        SitaraHeader(
            title = "Agent task",
            subtitle = task?.title ?: "Background run",
            onBack = {
                vm.closeAgent()
                nav.popBackStack()
            },
            actions = {
                if (task != null) {
                    androidx.compose.material3.IconButton(
                        onClick = { confirmDelete = true }
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Delete task",
                            tint = SitaraInk3,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )

        if (task == null) {
            EmptyState(
                icon = Icons.Filled.Stop,
                title = "Task nahi mila",
                body = "Ye task delete ho chuka hai, ya abhi load ho raha hai."
            )
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PixelCard(modifier = Modifier.fillMaxWidth(), glow = task.status == "RUNNING") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val color = when (task.status) {
                        "DONE" -> accent
                        "FAILED" -> MaterialTheme.colorScheme.error
                        "CANCELLED" -> SitaraInk3
                        else -> MaterialTheme.colorScheme.primary
                    }
                    StatusPill(task.status, color)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${task.progress}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = color
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { task.progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(PixelShape(2.dp)),
                    color = if (task.status == "FAILED") MaterialTheme.colorScheme.error else accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Created " + SimpleDateFormat("d MMM, HH:mm", Locale.getDefault())
                        .format(Date(task.createdAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3
                )
            }

            if (task.status == "QUEUED" || task.status == "RUNNING") {
                PixelCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Stop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Chal raha hai. Band karna ho to ruko.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { vm.cancelAgent(task.id) }) {
                            Text("STOP", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("PROMPT", style = MaterialTheme.typography.labelSmall, color = accent)
                Spacer(Modifier.height(4.dp))
                Text(
                    task.prompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("OUTPUT", style = MaterialTheme.typography.labelSmall, color = accent)
                Spacer(Modifier.height(6.dp))
                if (task.output.isBlank()) {
                    Text(
                        when (task.status) {
                            "FAILED" -> "Task fail hua. Neche timeline dekho."
                            "RUNNING", "QUEUED" -> "Sitara kaam kar rahi hai…"
                            else -> "Koi output nahi."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    MarkdownText(task.output)
                }
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("TIMELINE", style = MaterialTheme.typography.labelSmall, color = accent)
                Spacer(Modifier.height(8.dp))
                if (events.isEmpty()) {
                    Text(
                        "Abhi koi event nahi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    events.forEachIndexed { index, event ->
                        EventRow(event)
                        if (index != events.lastIndex) SitaraDivider()
                    }
                }
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Background agent sirf LLM se text jawab laata hai. Ye phone ki files, apps, settings ya payments ko touch nahi karta.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this task?") },
            text = { Text("Task, uske events aur output permanently delete ho jayenge.") },
            confirmButton = {
                TextButton(onClick = {
                    if (task != null) vm.deleteAgent(task.id)
                    confirmDelete = false
                    vm.closeAgent()
                    nav.popBackStack()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun EventRow(event: AgentEventEntity) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .padding(top = 6.dp)
                .size(5.dp)
                .clip(PixelShape(2.dp))
                .background(LocalSitaraAccent.current.copy(alpha = 0.7f))
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                event.text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(event.at)),
                style = MaterialTheme.typography.labelSmall,
                color = SitaraInk3
            )
        }
    }
}

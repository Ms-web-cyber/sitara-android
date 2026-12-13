package com.sitara.assistant.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.data.db.ReminderEntity
import com.sitara.assistant.ui.components.AccentButton
import com.sitara.assistant.ui.components.EmptyState
import com.sitara.assistant.ui.components.OrbState
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SectionLabel
import com.sitara.assistant.ui.components.SitaraOrb
import com.sitara.assistant.ui.components.StatusPill
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.util.TimeParser
import com.sitara.assistant.vm.SitaraViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(vm: SitaraViewModel, nav: NavController) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val tasks by vm.agentTasks.collectAsStateWithLifecycle()
    val providers by vm.providers.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current
    val now = System.currentTimeMillis()

    val provider = providers.firstOrNull { it.isDefault } ?: providers.firstOrNull()
    val orbState = when {
        vm.chatBusy -> OrbState.THINKING
        vm.listening -> OrbState.LISTENING
        else -> OrbState.IDLE
    }
    val upcoming = reminders.filter {
        it.enabled && it.triggerAt in (now - 60_000)..(now + 24 * 60 * 60_000)
    }.sortedBy { it.triggerAt }
    val running = tasks.filter { it.status == "QUEUED" || it.status == "RUNNING" }
    val date = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "SITARA",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        date,
                        style = MaterialTheme.typography.labelMedium,
                        color = SitaraInk3
                    )
                }
                StatusPill(
                    text = if (provider == null) "offline" else "online",
                    color = if (provider == null) MaterialTheme.colorScheme.error else accent
                )
            }
        }

        item {
            PixelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        vm.newConversation()
                        nav.navigate("chat") { launchSingleTop = true }
                    },
                glow = true
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(252.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SitaraOrb(
                        state = orbState,
                        modifier = Modifier.size((196f * settings.orbSize).dp),
                        style = settings.orbStyle,
                        intensity = settings.animation,
                        animate = !settings.reduceMotion
                    )
                }
                Text(
                    text = if (settings.userName.isBlank()) "Hello, I'm ${settings.assistantName}."
                    else "Hello, ${settings.userName}.",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = when {
                        vm.chatBusy -> "Soch rahi hoon…"
                        vm.listening -> "Sun rahi hoon…"
                        provider == null -> "Koi AI provider set nahi hai. Settings → Models & Providers."
                        else -> "${provider.name} · ${provider.model}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        item {
            Column {
                SectionLabel("Quick actions")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(
                        "New chat", Icons.Filled.Add, Modifier.weight(1f)
                    ) {
                        vm.newConversation()
                        nav.navigate("chat") { launchSingleTop = true }
                    }
                    QuickAction(
                        "Remind me", Icons.Filled.Alarm, Modifier.weight(1f)
                    ) { nav.navigate("routines") }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(
                        "Memory", Icons.Filled.Psychology, Modifier.weight(1f)
                    ) { nav.navigate("memory") }
                    QuickAction(
                        "Abilities", Icons.Filled.Bolt, Modifier.weight(1f)
                    ) { nav.navigate("abilities") }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("Next 24 hours", Modifier.weight(1f))
                Text(
                    "${upcoming.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SitaraInk3
                )
            }
        }

        if (upcoming.isEmpty()) {
            item {
                PixelCard {
                    Text(
                        "Koi reminder nahi hai. Home se \"Remind me\" dabao ya chat me bolo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(upcoming, key = { it.id }) { reminder ->
                ReminderRow(reminder) { vm.setReminderEnabled(reminder, false) }
            }
        }

        if (running.isNotEmpty()) {
            item { SectionLabel("Running agents", Modifier.padding(top = 4.dp)) }
            items(running, key = { it.id }) { task ->
                PixelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            vm.openAgent(task.id)
                            nav.navigate("agent")
                        }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                task.title,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${task.status} · ${task.progress}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = SitaraInk3
                            )
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = SitaraInk3)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("Recent chats", Modifier.weight(1f))
                Text(
                    "${conversations.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SitaraInk3
                )
            }
        }

        if (conversations.isEmpty()) {
            item {
                PixelCard {
                    Text(
                        "Abhi koi chat nahi hai. Pehla sawaal poochho — Sitara yaad rakhegi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    AccentButton("Start a chat", {
                        vm.newConversation()
                        nav.navigate("chat") { launchSingleTop = true }
                    }, icon = Icons.Filled.ChatBubbleOutline)
                }
            }
        } else {
            items(conversations.take(3), key = { it.id }) { conversation ->
                PixelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            vm.openConversation(conversation.id)
                            nav.navigate("chat") { launchSingleTop = true }
                        }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(PixelShape(8.dp))
                                .background(accent.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.ChatBubbleOutline,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                conversation.title,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                SimpleDateFormat("d MMM, HH:mm", Locale.getDefault())
                                    .format(Date(conversation.updatedAt)),
                                style = MaterialTheme.typography.labelSmall,
                                color = SitaraInk3
                            )
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = SitaraInk3)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = LocalSitaraAccent.current
    Column(
        modifier = modifier
            .clip(PixelShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(PixelShape(8.dp))
                .background(accent.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ReminderRow(reminder: ReminderEntity, onDone: () -> Unit) {
    val accent = LocalSitaraAccent.current
    PixelCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.NotificationsActive,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    reminder.title,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    TimeParser.describeNext(reminder.triggerAt) +
                        if (reminder.repeatRule != "NONE") " · ${reminder.repeatRule.lowercase()}" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3
                )
            }
            IconButton(onClick = onDone) {
                Icon(Icons.Filled.Check, contentDescription = "Mark done", tint = accent)
            }
        }
    }
}

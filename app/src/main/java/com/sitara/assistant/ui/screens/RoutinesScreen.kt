package com.sitara.assistant.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.data.db.ReminderEntity
import com.sitara.assistant.data.db.RoutineEntity
import com.sitara.assistant.ui.components.AccentButton
import com.sitara.assistant.ui.components.EmptyState
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SectionLabel
import com.sitara.assistant.ui.components.StatusPill
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.util.TimeParser
import com.sitara.assistant.vm.SitaraViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RoutinesScreen(vm: SitaraViewModel, nav: NavController) {
    val context = LocalContext.current
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val routines by vm.routines.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current

    var reminderOpen by remember { mutableStateOf(false) }
    var routineOpen by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var whenText by rememberSaveable { mutableStateOf("in 10 minutes") }
    var routineName by remember { mutableStateOf("") }
    var routinePrompt by remember { mutableStateOf("") }
    var routineHours by remember { mutableStateOf("24") }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) Toast.makeText(context, "Notifications on.", Toast.LENGTH_SHORT).show()
        else Toast.makeText(context, "Notifications off — reminder sirf app me dikhega.", Toast.LENGTH_SHORT).show()
    }
    val notificationsGranted = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    val exactAllowed = canScheduleExact(context)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { nav.popBackStack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        "ROUTINES",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "Reminders aur scheduled agent prompts — dono local.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { reminderOpen = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "New reminder", tint = accent)
                }
            }
        }

        if (!notificationsGranted || !exactAllowed) {
            item {
                PixelCard {
                    Text("Android permissions", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    if (!notificationsGranted) {
                        Text(
                            "Notifications band hain — reminder fire hoga par screen par kuch nahi dikhega.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        AccentButton("Allow notifications", {
                            if (Build.VERSION.SDK_INT >= 33) {
                                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        })
                    }
                    if (!exactAllowed) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Exact alarms allowed nahi hain. Reminders approximate honge (kuch minute late).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        AccentButton("Allow exact alarms", {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                runCatching { context.startActivity(intent) }
                            }
                        })
                    }
                }
            }
        }

        item { SectionLabel("Reminders", Modifier.padding(top = 2.dp)) }

        if (reminders.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.NotificationsActive,
                    title = "Koi reminder nahi",
                    body = "Natural language me likho — \"kal 9 baje\", \"daily 8 pm\", \"every 2 hours\".",
                    actionLabel = "New reminder",
                    onAction = { reminderOpen = true }
                )
            }
        }
        items(reminders, key = { it.id }) { reminder ->
            ReminderCard(vm, reminder)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("Routines", Modifier.weight(1f))
                TextButton(onClick = { routineOpen = true }) {
                    Text("+ NEW", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        if (!settings.allowBackgroundAgents) {
            item {
                PixelCard {
                    Text(
                        "Background agents off hain. Routine schedule ho sakta hai, par run karne ke liye Safety me on karna hoga.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    AccentButton("Open Safety", { nav.navigate("safety") })
                }
            }
        }

        if (routines.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Schedule,
                    title = "Koi routine nahi",
                    body = "Routine ek prompt hai jo set time par khud chalta hai, jaise \"subah 8 baje tech news summary\".",
                    actionLabel = "New routine",
                    onAction = { routineOpen = true }
                )
            }
        }
        items(routines, key = { it.id }) { routine ->
            RoutineCard(vm, routine)
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (reminderOpen) {
        val parsed = remember(whenText) {
            runCatching { TimeParser.parse(whenText) }.getOrNull()
        }
        AlertDialog(
            onDismissRequest = { reminderOpen = false },
            title = { Text("New reminder") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title (optional)") },
                        singleLine = true,
                        shape = PixelShape(8.dp)
                    )
                    OutlinedTextField(
                        value = whenText,
                        onValueChange = { whenText = it },
                        label = { Text("When") },
                        minLines = 2,
                        shape = PixelShape(8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("in 10 minutes", "in 1 hour", "tomorrow 9:00", "daily 9:00").forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .clip(PixelShape(5.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { whenText = preset }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(preset, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    if (parsed != null) {
                        Text(
                            "→ ${TimeParser.describeNext(parsed.triggerAt)}" +
                                if (parsed.repeatRule != "NONE") " · repeats ${parsed.repeatRule.lowercase()}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    Text(
                        "Natural: \"in 20 minutes\", \"kal 9 baje\", \"daily 8 pm\", \"every 2 hours\", \"weekdays 09:30\".",
                        style = MaterialTheme.typography.labelSmall,
                        color = SitaraInk3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val result = TimeParser.parse(whenText)
                        val finalTitle = title.ifBlank { result.title }
                        vm.addReminder(
                            finalTitle,
                            "",
                            result.triggerAt,
                            result.repeatRule,
                            result.repeatMinutes
                        )
                        title = ""
                        whenText = "in 10 minutes"
                        reminderOpen = false
                    }
                ) { Text("Schedule") }
            },
            dismissButton = {
                TextButton(onClick = { reminderOpen = false }) { Text("Cancel") }
            }
        )
    }

    if (routineOpen) {
        AlertDialog(
            onDismissRequest = { routineOpen = false },
            title = { Text("New routine") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = routineName,
                        onValueChange = { routineName = it },
                        label = { Text("Routine name") },
                        singleLine = true,
                        shape = PixelShape(8.dp)
                    )
                    OutlinedTextField(
                        value = routinePrompt,
                        onValueChange = { routinePrompt = it },
                        label = { Text("Prompt") },
                        minLines = 4,
                        shape = PixelShape(8.dp)
                    )
                    OutlinedTextField(
                        value = routineHours,
                        onValueChange = { routineHours = it.filter(Char::isDigit) },
                        label = { Text("Every N hours (minimum 1)") },
                        singleLine = true,
                        shape = PixelShape(8.dp)
                    )
                    Text(
                        "WorkManager network ka wait karega aur battery-friendly window me chalega. Phone doze me ho to delay ho sakta hai.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SitaraInk3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = routinePrompt.isNotBlank(),
                    onClick = {
                        val hours = (routineHours.toIntOrNull() ?: 24).coerceAtLeast(1)
                        vm.addRoutine(
                            routineName,
                            routinePrompt,
                            hours * 60
                        )
                        routineName = ""
                        routinePrompt = ""
                        routineHours = "24"
                        routineOpen = false
                    }
                ) { Text("Schedule") }
            },
            dismissButton = {
                TextButton(onClick = { routineOpen = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ReminderCard(vm: SitaraViewModel, reminder: ReminderEntity) {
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
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    TimeParser.describeNext(reminder.triggerAt) +
                        if (reminder.repeatRule != "NONE") {
                            " · " + when (reminder.repeatRule) {
                                "MINUTES" -> "every ${reminder.repeatMinutes} min"
                                "WEEKDAYS" -> "weekdays"
                                else -> reminder.repeatRule.lowercase()
                            }
                        } else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3
                )
            }
            Switch(
                checked = reminder.enabled,
                onCheckedChange = { vm.setReminderEnabled(reminder, it) }
            )
            IconButton(onClick = { vm.deleteReminder(reminder) }) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Delete reminder",
                    tint = SitaraInk3,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun RoutineCard(vm: SitaraViewModel, routine: RoutineEntity) {
    val accent = LocalSitaraAccent.current
    val statusColor = when {
        routine.lastStatus.startsWith("Done") -> accent
        routine.lastStatus.startsWith("Failed") -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    PixelCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    routine.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "every ${routine.intervalMinutes / 60}h · ${routine.lastStatus}",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }
            StatusPill(
                if (routine.enabled) "on" else "off",
                if (routine.enabled) accent else SitaraInk3
            )
            IconButton(
                onClick = { vm.runRoutineNow(routine) },
                enabled = routine.enabled
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = "Run now",
                    tint = if (routine.enabled) accent else SitaraInk3
                )
            }
            IconButton(onClick = { vm.setRoutineEnabled(routine, !routine.enabled) }) {
                Icon(
                    Icons.Filled.Schedule,
                    contentDescription = if (routine.enabled) "Disable" else "Enable",
                    tint = SitaraInk3,
                    modifier = Modifier.size(17.dp)
                )
            }
            IconButton(onClick = { vm.deleteRoutine(routine) }) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Delete routine",
                    tint = SitaraInk3,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        if (routine.prompt.isNotBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(
                routine.prompt,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        routine.lastRunAt?.let { at ->
            Spacer(Modifier.height(4.dp))
            Text(
                "Last run: " + SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(at)),
                style = MaterialTheme.typography.labelSmall,
                color = SitaraInk3
            )
        }
    }
}

private fun canScheduleExact(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    return alarmManager.canScheduleExactAlarms()
}

package com.sitara.assistant.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.data.db.MessageEntity
import com.sitara.assistant.data.prefs.AppSettings
import com.sitara.assistant.ui.components.AccentButton
import com.sitara.assistant.ui.components.MarkdownText
import com.sitara.assistant.ui.components.OrbState
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SitaraOrb
import com.sitara.assistant.ui.components.StatusPill
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(vm: SitaraViewModel, nav: NavController) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val providers by vm.providers.collectAsStateWithLifecycle()
    val messages = vm.messages
    val streaming = vm.streamingText
    val busy = vm.chatBusy
    val accent = LocalSitaraAccent.current
    val provider = providers.firstOrNull { it.isDefault } ?: providers.firstOrNull()

    var input by rememberSaveable { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var renameOpen by remember { mutableStateOf(false) }
    var deleteOpen by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.attach(uri)
    }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            vm.startListening()
        } else {
            Toast.makeText(context, "Microphone permission chahiye.", Toast.LENGTH_SHORT).show()
        }
    }

    fun onMic() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            if (vm.listening) vm.stopListening() else vm.startListening()
        } else {
            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(vm.transcript) {
        val spoken = vm.transcript
        if (spoken.isNotBlank()) {
            input = spoken
            vm.clearTranscript()
        }
    }
    LaunchedEffect(messages.size, streaming.isNotBlank()) {
        val total = messages.size + if (streaming.isNotBlank()) 1 else 0
        if (total > 0) runCatching { listState.scrollToItem(total - 1) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = vm.activeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (provider == null) MaterialTheme.colorScheme.error else accent)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = provider?.let { "${it.name} · ${it.model}" } ?: "No provider yet",
                        style = MaterialTheme.typography.labelSmall,
                        color = SitaraInk3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = {
                vm.newConversation()
                input = ""
            }) {
                Icon(Icons.Filled.Add, contentDescription = "New chat", tint = accent)
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Chat menu",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("New chat") },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            vm.newConversation()
                            input = ""
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Rename") },
                        enabled = vm.activeConversationId != null,
                        leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            renameText = vm.activeTitle
                            renameOpen = true
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete conversation") },
                        enabled = vm.activeConversationId != null,
                        leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            deleteOpen = true
                        }
                    )
                }
            }
        }

        vm.chatError?.let { error ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(PixelShape(8.dp))
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.error.copy(alpha = 0.45f),
                        PixelShape(8.dp)
                    )
                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = vm::clearChatError) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Dismiss",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (messages.isEmpty() && streaming.isBlank()) {
            ChatEmpty(
                settings = settings,
                providerMissing = provider == null,
                modifier = Modifier.weight(1f),
                onPrompt = { input = it },
                onOpenProviders = { nav.navigate("providers") }
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    val isLastAssistant = message.role == "assistant" &&
                        message.id == messages.lastOrNull { it.role == "assistant" }?.id
                    MessageBubble(
                        message = message,
                        settings = settings,
                        accent = accent,
                        isLastAssistant = isLastAssistant,
                        onCopy = {
                            clipboard.setText(AnnotatedString(message.content))
                            Toast.makeText(context, "Copied.", Toast.LENGTH_SHORT).show()
                        },
                        onSpeak = { vm.speak(message.content) },
                        onRetry = { vm.regenerate() }
                    )
                }
                if (streaming.isNotBlank()) {
                    item {
                        StreamingBubble(settings, accent, streaming)
                    }
                }
            }
        }

        vm.voiceError?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
        }

        val attachment = vm.pendingAttachment
        if (attachment != null || vm.attachmentBusy) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (vm.attachmentBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = accent
                    )
                } else {
                    Icon(
                        Icons.Filled.AttachFile,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = attachment?.name ?: "Attachment padh rahi hoon…",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = vm::clearAttachment, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Remove attachment",
                        tint = SitaraInk3,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (vm.listening) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "LISTENING — bolne ke baad mic dobara dabao",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = vm::stopListening) {
                    Text("STOP", style = MaterialTheme.typography.labelSmall, color = accent)
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { fileLauncher.launch(arrayOf("*/*")) },
                    enabled = !vm.attachmentBusy,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        Icons.Filled.AttachFile,
                        contentDescription = "Attach file",
                        tint = if (vm.attachmentBusy) SitaraInk3 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 46.dp, max = 140.dp),
                    placeholder = {
                        Text(
                            "Message ${settings.assistantName}…",
                            style = MaterialTheme.typography.bodySmall,
                            color = SitaraInk3
                        )
                    },
                    maxLines = 5,
                    shape = PixelShape(10.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                        cursorColor = accent
                    )
                )
                IconButton(onClick = ::onMic, modifier = Modifier.size(44.dp)) {
                    Icon(
                        Icons.Filled.Mic,
                        contentDescription = if (vm.listening) "Stop listening" else "Speak",
                        tint = if (vm.listening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (busy) {
                    IconButton(onClick = vm::stopReply, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop reply", tint = accent)
                    }
                } else {
                    IconButton(
                        onClick = {
                            vm.sendMessage(input)
                            input = ""
                        },
                        enabled = input.isNotBlank() || attachment != null,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (input.isNotBlank() || attachment != null) accent else SitaraInk3
                        )
                    }
                }
            }
        }
    }

    if (renameOpen) {
        AlertDialog(
            onDismissRequest = { renameOpen = false },
            title = { Text("Rename chat") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Title") },
                    shape = PixelShape(8.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val id = vm.activeConversationId
                    if (id != null && renameText.isNotBlank()) {
                        vm.renameConversation(id, renameText)
                    }
                    renameOpen = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameOpen = false }) { Text("Cancel") }
            }
        )
    }

    if (deleteOpen) {
        AlertDialog(
            onDismissRequest = { deleteOpen = false },
            title = { Text("Delete this chat?") },
            text = { Text("Conversation aur uske messages permanently delete ho jayenge. Ye wapas nahi aayega.") },
            confirmButton = {
                TextButton(onClick = {
                    val id = vm.activeConversationId
                    if (id != null) vm.deleteConversation(id)
                    deleteOpen = false
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteOpen = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ChatEmpty(
    settings: AppSettings,
    providerMissing: Boolean,
    modifier: Modifier = Modifier,
    onPrompt: (String) -> Unit,
    onOpenProviders: () -> Unit
) {
    val accent = LocalSitaraAccent.current
    val prompts = listOf(
        "Aaj ke din ka short plan banao",
        "5 minute baad paani yaad dilana",
        "Mera naam yaad rakho",
        "Ek simple business idea do"
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SitaraOrb(
            state = OrbState.IDLE,
            modifier = Modifier.size((110f * settings.orbSize).dp),
            style = settings.orbStyle,
            intensity = settings.animation,
            animate = !settings.reduceMotion
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Kya baat hai?",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Type karo, bolo, ya file bhejo. Sitara memory me rakhegi jo tum kehte ho.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            prompts.forEach { prompt ->
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clip(PixelShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, PixelShape(8.dp))
                        .clickable { onPrompt(prompt) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
        if (providerMissing) {
            Spacer(Modifier.height(20.dp))
            AccentButton("Add a provider", onOpenProviders)
        }
    }
}

@Composable
private fun MessageBubble(
    message: MessageEntity,
    settings: AppSettings,
    accent: Color,
    isLastAssistant: Boolean,
    onCopy: () -> Unit,
    onSpeak: () -> Unit,
    onRetry: () -> Unit
) {
    val isUser = message.role == "user"
    if (isUser) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Column(
                modifier = Modifier.widthIn(max = 340.dp),
                horizontalAlignment = Alignment.End
            ) {
                Box(
                    modifier = Modifier
                        .clip(PixelShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            PixelShape(10.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        val attachmentName = runCatching {
                            org.json.JSONObject(message.attachmentJson).optString("name")
                        }.getOrDefault("")
                        if (attachmentName.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .padding(bottom = 6.dp)
                                    .clip(PixelShape(5.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.AttachFile,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    attachmentName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (message.content.isNotBlank()) {
                            Text(
                                message.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Text(
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.createdAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
        return
    }

    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SitaraOrb(
                state = OrbState.IDLE,
                modifier = Modifier.size(20.dp),
                style = settings.orbStyle,
                intensity = 0.8f,
                animate = false
            )
            Spacer(Modifier.width(6.dp))
            Text(
                settings.assistantName.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            if (message.status == "STOPPED") {
                Spacer(Modifier.width(8.dp))
                StatusPill("stopped", MaterialTheme.colorScheme.error)
            }
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PixelShape(10.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                    PixelShape(10.dp)
                )
                .padding(12.dp)
        ) {
            if (message.content.isBlank()) {
                Text(
                    "(empty reply)",
                    style = MaterialTheme.typography.bodySmall,
                    color = SitaraInk3
                )
            } else {
                MarkdownText(message.content)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Filled.ContentCopy,
                    contentDescription = "Copy reply",
                    tint = SitaraInk3,
                    modifier = Modifier.size(15.dp)
                )
            }
            IconButton(onClick = onSpeak, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Filled.VolumeUp,
                    contentDescription = "Read aloud",
                    tint = SitaraInk3,
                    modifier = Modifier.size(16.dp)
                )
            }
            if (isLastAssistant) {
                IconButton(onClick = onRetry, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = "Regenerate",
                        tint = SitaraInk3,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.createdAt)),
                style = MaterialTheme.typography.labelSmall,
                color = SitaraInk3
            )
        }
    }
}

@Composable
private fun StreamingBubble(settings: AppSettings, accent: Color, text: String) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SitaraOrb(
                state = OrbState.SPEAKING,
                modifier = Modifier.size(20.dp),
                style = settings.orbStyle,
                intensity = 1f,
                animate = !settings.reduceMotion
            )
            Spacer(Modifier.width(6.dp))
            Text(
                settings.assistantName.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "writing…",
                style = MaterialTheme.typography.labelSmall,
                color = SitaraInk3
            )
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PixelShape(10.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    PixelShape(10.dp)
                )
                .padding(12.dp)
        ) {
            Column {
                MarkdownText(text)
                Text(
                    "▍",
                    style = MaterialTheme.typography.bodyMedium,
                    color = accent
                )
            }
        }
    }
}

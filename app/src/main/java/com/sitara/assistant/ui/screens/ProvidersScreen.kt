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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.data.db.ProviderEntity
import com.sitara.assistant.ui.components.AccentButton
import com.sitara.assistant.ui.components.EmptyState
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SitaraDivider
import com.sitara.assistant.ui.components.SitaraField
import com.sitara.assistant.ui.components.SitaraHeader
import com.sitara.assistant.ui.components.StatusPill
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ProviderPreset(
    val label: String,
    val name: String,
    val baseUrl: String,
    val model: String,
    val needsKey: Boolean = true
)

private val presets = listOf(
    ProviderPreset("OpenAI", "OpenAI", "https://api.openai.com/v1", "gpt-4o-mini"),
    ProviderPreset("OpenRouter", "OpenRouter", "https://openrouter.ai/api/v1", "openai/gpt-4o-mini"),
    ProviderPreset("Groq", "Groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
    ProviderPreset(
        "Gemini",
        "Gemini",
        "https://generativelanguage.googleapis.com/v1beta/openai",
        "gemini-2.0-flash"
    ),
    ProviderPreset("Ollama", "Ollama", "http://127.0.0.1:11434/v1", "qwen3-vl:8b", needsKey = false),
    ProviderPreset("LM Studio", "LM Studio", "http://127.0.0.1:1234/v1", "local-model", needsKey = false)
)

@Composable
fun ProvidersScreen(vm: SitaraViewModel, nav: NavController) {
    val providers by vm.providers.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current
    var editorOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ProviderEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<ProviderEntity?>(null) }

    Column(Modifier.fillMaxSize()) {
        SitaraHeader(
            title = "Models & providers",
            subtitle = "Keys Android Keystore me encrypted. APK me koi key nahi.",
            onBack = { nav.popBackStack() },
            actions = {
                IconButton(onClick = {
                    editing = null
                    editorOpen = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add provider", tint = accent)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PixelCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Key,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Keys never leave this phone except in requests to the provider you chose.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            vm.providerTest?.let { message ->
                Surface(
                    color = if (message.startsWith("✓")) {
                        accent.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                    },
                    shape = PixelShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (message.startsWith("✓")) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = if (message.startsWith("✓")) accent else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = vm::clearProviderTest) { Text("OK") }
                    }
                }
            }

            if (providers.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.Storage,
                    title = "Koi provider nahi",
                    body = "OpenAI-compatible endpoint add karo: OpenAI, OpenRouter, Groq, Gemini, Ollama, LM Studio ya apna server. Chat ke liye kam se kam ek provider chahiye.",
                    actionLabel = "Add provider",
                    onAction = {
                        editing = null
                        editorOpen = true
                    }
                )
            }

            providers.forEach { provider ->
                ProviderCard(
                    provider = provider,
                    testing = vm.testingProviderId == provider.id,
                    testMessage = vm.providerTest,
                    onDefault = { vm.setDefaultProvider(provider.id) },
                    onTest = { vm.testProvider(provider.id) },
                    onEdit = {
                        editing = provider
                        editorOpen = true
                    },
                    onDelete = { deleteTarget = provider }
                )
            }

            PixelCard {
                Text("Supported endpoints", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Sitara uses the OpenAI chat-completions format. Gemini goes through Google's OpenAI compatibility layer. Local servers need no key; the phone reaches 127.0.0.1 only if the server runs on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (editorOpen) {
        ProviderEditor(
            existing = editing,
            onDismiss = { editorOpen = false },
            onSave = { name, baseUrl, model, key, makeDefault ->
                vm.saveProvider(
                    id = editing?.id,
                    name = name,
                    baseUrl = baseUrl,
                    model = model,
                    apiKey = key,
                    makeDefault = makeDefault
                ) { editorOpen = false }
            }
        )
    }

    deleteTarget?.let { provider ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete provider?") },
            text = { Text("\"${provider.name}\" aur uski encrypted key delete ho jayegi. Chat tab tak kaam nahi karega jab tak naya provider na ho.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteProvider(provider)
                    deleteTarget = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProviderCard(
    provider: ProviderEntity,
    testing: Boolean,
    testMessage: String?,
    onDefault: () -> Unit,
    onTest: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = LocalSitaraAccent.current
    PixelCard(modifier = Modifier.fillMaxWidth(), glow = provider.isDefault) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        provider.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (provider.isDefault) {
                        Spacer(Modifier.width(6.dp))
                        StatusPill("default", accent)
                    }
                }
                Text(
                    provider.model,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onTest, enabled = !testing) {
                if (testing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = accent
                    )
                } else {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "Test connection",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = SitaraInk3,
                    modifier = Modifier.size(17.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = SitaraInk3,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            provider.baseUrl,
            style = MaterialTheme.typography.labelSmall,
            color = SitaraInk3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when (provider.lastTestOk) {
                    true -> "last test: ok"
                    false -> "last test: failed"
                    null -> "not tested yet"
                } + provider.lastTestAt?.let {
                    " · " + SimpleDateFormat("d MMM HH:mm", Locale.getDefault()).format(Date(it))
                }.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = when (provider.lastTestOk) {
                    true -> accent
                    false -> MaterialTheme.colorScheme.error
                    null -> SitaraInk3
                },
                modifier = Modifier.weight(1f)
            )
            if (!provider.isDefault) {
                TextButton(onClick = onDefault) {
                    Text("SET DEFAULT", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        if (!provider.lastTestMessage.isBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                provider.lastTestMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProviderEditor(
    existing: ProviderEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?, Boolean) -> Unit
) {
    val accent = LocalSitaraAccent.current
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var baseUrl by remember { mutableStateOf(existing?.baseUrl ?: "") }
    var model by remember { mutableStateOf(existing?.model ?: "") }
    var key by remember { mutableStateOf("") }
    var makeDefault by remember { mutableStateOf(existing?.isDefault ?: true) }
    var selectedPreset by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 640.dp),
            color = MaterialTheme.colorScheme.surface,
            shape = PixelShape(12.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    if (existing == null) "Add provider" else "Edit provider",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Preset chuno ya apna OpenAI-compatible server likho.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.take(3).forEach { preset ->
                        PresetChip(
                            label = preset.label,
                            selected = selectedPreset == preset.label,
                            accent = accent
                        ) {
                            selectedPreset = preset.label
                            name = preset.name
                            baseUrl = preset.baseUrl
                            model = preset.model
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.drop(3).forEach { preset ->
                        PresetChip(
                            label = preset.label,
                            selected = selectedPreset == preset.label,
                            accent = accent
                        ) {
                            selectedPreset = preset.label
                            name = preset.name
                            baseUrl = preset.baseUrl
                            model = preset.model
                        }
                    }
                }

                SitaraField(name, { name = it }, "Display name")
                SitaraField(baseUrl, { baseUrl = it }, "Base URL", placeholder = "https://api.openai.com/v1")
                SitaraField(model, { model = it }, "Model", placeholder = "gpt-4o-mini")
                SitaraField(
                    value = key,
                    onValueChange = { key = it },
                    label = if (existing == null) "API key" else "API key (blank = keep current)",
                    singleLine = true,
                    placeholder = "sk-…",
                    visualTransformation = PasswordVisualTransformation()
                )
                Text(
                    "Key seedha Android Keystore se encrypt hoti hai. Logs, export aur backup me kabhi nahi jati.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Checkbox(
                        checked = makeDefault,
                        onCheckedChange = { makeDefault = it }
                    )
                    Text(
                        "Use this provider by default",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SitaraDivider()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentButton(
                        "Save",
                        onClick = {
                            val apiKey = if (existing == null) {
                                key
                            } else {
                                key.ifBlank { null }
                            }
                            onSave(name, baseUrl, model, apiKey, makeDefault)
                        },
                        enabled = baseUrl.isNotBlank() && model.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("CANCEL", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChip(label: String, selected: Boolean, accent: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(PixelShape(6.dp))
            .background(
                if (selected) accent.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                1.dp,
                if (selected) accent else MaterialTheme.colorScheme.outline,
                PixelShape(6.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

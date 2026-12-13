package com.sitara.assistant.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.ui.components.AccentButton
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

@Composable
fun VoiceScreen(vm: SitaraViewModel, nav: NavController) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current
    val sample = "Namaste, main ${settings.assistantName} hoon. Tumhara din shubh ho."

    val micPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.startListening()
        else Toast.makeText(context, "Microphone permission ke bina sun nahi sakti.", Toast.LENGTH_SHORT).show()
    }

    fun toggleListening() {
        if (vm.listening) {
            vm.stopListening()
            return
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            vm.startListening()
        } else {
            micPermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SitaraHeader(
            title = "Voice",
            subtitle = "Bol kar poochho, sun kar jawab lo.",
            onBack = { nav.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            SitaraOrb(
                state = when {
                    vm.listening -> OrbState.LISTENING
                    vm.chatBusy -> OrbState.THINKING
                    else -> OrbState.IDLE
                },
                modifier = Modifier.size((170f * settings.orbSize).dp),
                style = settings.orbStyle,
                intensity = settings.animation,
                animate = !settings.reduceMotion
            )
            Spacer(Modifier.height(16.dp))
            Text(
                when {
                    vm.listening -> "SUN RAHI HOON…"
                    vm.chatBusy -> "SOCH RAHI HOON…"
                    else -> "MIC DABAO AUR BOLO"
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (vm.listening) accent else SitaraInk3
            )
            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(
                        if (vm.listening) MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                        else accent.copy(alpha = 0.14f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.IconButton(
                    onClick = ::toggleListening,
                    modifier = Modifier.size(68.dp)
                ) {
                    Icon(
                        if (vm.listening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = if (vm.listening) "Stop" else "Start listening",
                        tint = if (vm.listening) MaterialTheme.colorScheme.error else accent,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            if (vm.transcript.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                PixelCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "HEARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        vm.transcript,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentButton("Say it", {
                            vm.speak(vm.transcript)
                        }, icon = Icons.Filled.VolumeUp)
                        OutlinedButton(
                            onClick = vm::clearTranscript,
                            shape = PixelShape(8.dp)
                        ) { Text("CLEAR", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }

            vm.voiceError?.let { error ->
                Spacer(Modifier.height(10.dp))
                Text(
                    error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = vm::clearVoiceError) { Text("Dismiss") }
            }

            Spacer(Modifier.height(20.dp))

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                ToggleRow(
                    title = "Har reply bol kar sunao",
                    subtitle = "Chat me jawab aate hi TTS padhega. Headphones me achha lagta hai.",
                    checked = settings.speakReplies,
                    onCheckedChange = { on ->
                        vm.updateSettings { it.copy(speakReplies = on) }
                    }
                )
                SitaraDivider()
                Text(
                    "Speech rate · ${"%.1f".format(settings.speechRate)}×",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = settings.speechRate,
                    onValueChange = { rate ->
                        vm.updateSettings { it.copy(speechRate = rate) }
                    },
                    valueRange = 0.5f..2f,
                    steps = 14,
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline
                    )
                )
                Text(
                    "Pitch · ${"%.1f".format(settings.speechPitch)}×",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = settings.speechPitch,
                    onValueChange = { pitch ->
                        vm.updateSettings { it.copy(speechPitch = pitch) }
                    },
                    valueRange = 0.5f..2f,
                    steps = 14,
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AccentButton("Test voice", {
                        vm.speak(sample)
                    }, icon = Icons.Filled.VolumeUp)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = vm::stopSpeaking) {
                        Text("STOP", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Honest notes", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Bullet("Speech recognition phone ke Android engine par chalta hai. Offline language packs na ho to network chahiye.")
                Bullet("TTS ki quality phone ke installed voice engine par depend karti hai.")
                Bullet("Voice data Sitara ke servers par nahi jata — koi Sitara server hai hi nahi.")
                Bullet("Mic sirf tab chalta hai jab tum button dabate ho.")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Bullet(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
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

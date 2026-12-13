package com.sitara.assistant.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sitara.assistant.ui.components.AccentButton
import com.sitara.assistant.ui.components.GhostButton
import com.sitara.assistant.ui.components.OrbState
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.PixelShape
import com.sitara.assistant.ui.components.SitaraField
import com.sitara.assistant.ui.components.SitaraOrb
import com.sitara.assistant.ui.components.ToggleRow
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel

@Composable
fun OnboardingScreen(vm: SitaraViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current
    var step by rememberSaveable { mutableStateOf(0) }

    var userName by rememberSaveable { mutableStateOf(settings.userName) }
    var assistantName by rememberSaveable { mutableStateOf(settings.assistantName) }
    var memoryOn by rememberSaveable { mutableStateOf(settings.memoryEnabled) }
    var speakOn by rememberSaveable { mutableStateOf(settings.speakReplies) }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "SITARA",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Text(
                "0${step + 1} / 03",
                style = MaterialTheme.typography.labelMedium,
                color = SitaraInk3
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { index ->
                Box(
                    Modifier
                        .weight(if (index == step) 2f else 1f)
                        .height(3.dp)
                        .clip(PixelShape(2.dp))
                        .background(
                            if (index <= step) accent.copy(alpha = if (index == step) 1f else 0.45f)
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }

        Spacer(Modifier.height(34.dp))

        when (step) {
            0 -> {
                SitaraOrb(
                    state = OrbState.IDLE,
                    modifier = Modifier.size(190.dp),
                    style = settings.orbStyle,
                    intensity = settings.animation,
                    animate = !settings.reduceMotion
                )
                Spacer(Modifier.height(28.dp))
                Text(
                    "Ek companion jo\ntumhare saath sochti hai.",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "Sitara ek local-first assistant hai. Chat, yaad-dash, reminders aur routines — sab is phone par. AI provider tum chunte ho, aur API key sirf tumhari rehti hai.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(26.dp))
                PixelCard(glow = true) {
                    InfoRow(
                        title = "Tumhari key, tumhara phone",
                        body = "Keys Android Keystore se encrypt hoti hain. Export aur logs me kabhi nahi jaati."
                    )
                    Spacer(Modifier.height(10.dp))
                    InfoRow(
                        title = "Koi fake actions nahi",
                        body = "Sitara apne aap dusri apps, files ya paise nahi chhuti. Har action tumhare saamne hota hai."
                    )
                }
                Spacer(Modifier.height(28.dp))
                AccentButton(
                    "Shuru karo",
                    onClick = { step = 1 },
                    icon = Icons.Filled.ArrowForward,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "By continuing you agree to the AGPL-3.0 licence and the privacy notes in Settings.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3,
                    textAlign = TextAlign.Center
                )
            }

            1 -> {
                SitaraOrb(
                    state = OrbState.LISTENING,
                    modifier = Modifier.size(130.dp),
                    style = settings.orbStyle,
                    intensity = settings.animation,
                    animate = !settings.reduceMotion
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    "Naam kya rakhein?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Ye sirf is phone par rehta hai. Tum kabhi bhi badal sakte ho.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                SitaraField(
                    value = userName,
                    onValueChange = { userName = it.take(40) },
                    label = "Tumhara naam",
                    placeholder = "e.g. Aarav"
                )
                Spacer(Modifier.height(12.dp))
                SitaraField(
                    value = assistantName,
                    onValueChange = { assistantName = it.take(24) },
                    label = "Companion ka naam",
                    placeholder = "Sitara"
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Default Sitara hai. Chaho to apna naam do — jaise Tara, Noor ya Nova.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3
                )
                Spacer(Modifier.height(28.dp))
                AccentButton(
                    "Aage",
                    onClick = {
                        if (assistantName.isBlank()) assistantName = "Sitara"
                        step = 2
                    },
                    icon = Icons.Filled.ArrowForward,
                    modifier = Modifier.fillMaxWidth()
                )
                GhostButton("Wapas", { step = 0 }, modifier = Modifier.fillMaxWidth())
            }

            else -> {
                SitaraOrb(
                    state = OrbState.THINKING,
                    modifier = Modifier.size(130.dp),
                    style = settings.orbStyle,
                    intensity = settings.animation,
                    animate = !settings.reduceMotion
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    "Shuru kisi safe default se.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Baad me Settings se sab kuch control kar sakte ho.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                PixelCard {
                    ToggleRow(
                        title = "Memory on rakho",
                        subtitle = "Jo tum bologe, Sitara yaad rakh sakti hai. Tum list dekh aur mita sakte ho.",
                        checked = memoryOn,
                        onCheckedChange = { memoryOn = it }
                    )
                    ToggleRow(
                        title = "Reply bol kar sunao",
                        subtitle = "Har jawab text-to-speech se padha jayega. Baad me band kar sakte ho.",
                        checked = speakOn,
                        onCheckedChange = { speakOn = it }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Reminders ke liye notifications",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Abhi allow karo, warna reminder chupchaap miss ho sakta hai.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= 33) {
                                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        ) {
                            Text("ALLOW", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                PixelCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Filled.Security,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Network integrations, background agents aur remote skills default OFF hain. Jab chaho Safety me on karna.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                PixelCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Chat ke liye ek OpenAI-compatible provider chahiye. Settings → Models & Providers me add kar sakte ho. Bina provider ke Sitara jawab nahi de sakti — aur ye UI sach batati hai.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(26.dp))
                AccentButton(
                    "Sitara me pravesh",
                    onClick = {
                        val assistant = assistantName.ifBlank { "Sitara" }
                        vm.updateSettings {
                            it.copy(
                                onboardingDone = true,
                                userName = userName.trim(),
                                assistantName = assistant,
                                memoryEnabled = memoryOn,
                                speakReplies = speakOn
                            )
                        }
                    },
                    icon = Icons.Filled.ArrowForward,
                    modifier = Modifier.fillMaxWidth()
                )
                GhostButton("Wapas", { step = 1 }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun InfoRow(title: String, body: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .padding(top = 5.dp)
                .clip(PixelShape(3.dp))
                .background(LocalSitaraAccent.current)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

package com.sitara.assistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sitara.assistant.BuildConfig
import com.sitara.assistant.ui.components.OrbState
import com.sitara.assistant.ui.components.PixelCard
import com.sitara.assistant.ui.components.SitaraHeader
import com.sitara.assistant.ui.components.SitaraOrb
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraInk3
import com.sitara.assistant.vm.SitaraViewModel

@Composable
fun AboutScreen(vm: SitaraViewModel, nav: NavController) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val accent = LocalSitaraAccent.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SitaraHeader(
            title = "About",
            subtitle = "Sitara kya hai, aur kya nahi.",
            onBack = { nav.popBackStack() }
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SitaraOrb(
                    state = OrbState.IDLE,
                    modifier = Modifier.size(140.dp),
                    style = settings.orbStyle,
                    intensity = settings.animation,
                    animate = !settings.reduceMotion
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "SITARA",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "A local-first AI companion for Android",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("The idea", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Sitara ek independent, native Android reimplementation hai jo Roamies ke design aur product ideas se inspired hai. Roamies ka source code ya assets copy nahi kiye gaye. Ye project Roamies team se affiliated nahi hai.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Design language: deep teal ink, mint LED glow, pixel-cut frames aur ek dot-matrix companion — phone ke liye dobara socha gaya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Privacy in one line", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Chats, memory, reminders, routines, agents aur keys is phone par rehte hain. Network sirf tumhare chune hue AI provider aur (agar on karo) MCP handshake test ke liye use hota hai.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Code,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Honest limitations", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Bullet("v1 me MCP tool calls nahi hain — sirf handshake test.")
                Bullet("Skills local instruction packs hain; remote code install nahi hota.")
                Bullet("Background agents sirf LLM text output dete hain; phone control nahi.")
                Bullet("Exact reminders ke liye Android permission aur vendor battery settings chahiye.")
                Bullet("Routines WorkManager par hain, isliye 15-minute minimum aur OS delays possible hain.")
                Bullet("Voice quality phone ke TTS/STT engine par depend karti hai.")
            }

            PixelCard(modifier = Modifier.fillMaxWidth()) {
                Text("Licence", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Sitara is free software under the GNU Affero General Public License v3.0. You may study, change and share it under the same licence. There is no warranty.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Third-party libraries: AndroidX, Jetpack Compose, Room, DataStore, WorkManager, OkHttp, Kotlin Coroutines — each under its own licence.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SitaraInk3
                )
            }

            PixelCard(glow = true, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Built for the phone in your pocket, not a server in someone else's.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun Bullet(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            "—",
            style = MaterialTheme.typography.bodySmall,
            color = LocalSitaraAccent.current
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

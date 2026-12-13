package com.sitara.assistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sitara.assistant.ui.components.OrbState
import com.sitara.assistant.ui.components.SitaraOrb
import com.sitara.assistant.ui.screens.AbilitiesScreen
import com.sitara.assistant.ui.screens.AboutScreen
import com.sitara.assistant.ui.screens.AgentScreen
import com.sitara.assistant.ui.screens.AppearanceScreen
import com.sitara.assistant.ui.screens.ChatScreen
import com.sitara.assistant.ui.screens.CompanionScreen
import com.sitara.assistant.ui.screens.HomeScreen
import com.sitara.assistant.ui.screens.MemoryScreen
import com.sitara.assistant.ui.screens.OnboardingScreen
import com.sitara.assistant.ui.screens.PrivacyScreen
import com.sitara.assistant.ui.screens.ProvidersScreen
import com.sitara.assistant.ui.screens.RoutinesScreen
import com.sitara.assistant.ui.screens.SafetyScreen
import com.sitara.assistant.ui.screens.SettingsScreen
import com.sitara.assistant.ui.screens.StorageScreen
import com.sitara.assistant.ui.screens.VoiceScreen
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import com.sitara.assistant.ui.theme.SitaraBg
import com.sitara.assistant.ui.theme.SitaraTheme
import com.sitara.assistant.vm.SitaraViewModel

private data class Tab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val tabs = listOf(
    Tab("home", "Home", Icons.Filled.Home),
    Tab("chat", "Chat", Icons.Filled.ChatBubbleOutline),
    Tab("memory", "Memory", Icons.Filled.Psychology),
    Tab("abilities", "Abilities", Icons.Filled.Bolt),
    Tab("settings", "Settings", Icons.Filled.Settings)
)

@Composable
fun SitaraRoot() {
    val vm: SitaraViewModel = viewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appName = remember(context) {
        runCatching {
            context.applicationInfo.loadLabel(context.packageManager).toString()
        }.getOrDefault("Sitara")
    }

    if (!vm.ready) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SitaraBg)
                .semantics { contentDescription = "$appName loading" },
            contentAlignment = Alignment.Center
        ) {
            SitaraTheme(settings = settings.copy(themeMode = "dark", accent = "mint")) {
                SitaraOrb(
                    state = OrbState.SLEEPING,
                    modifier = Modifier.size(96.dp),
                    style = "orb",
                    intensity = 0.8f,
                    animate = false
                )
            }
        }
        return
    }

    SitaraTheme(settings = settings) {
        if (!settings.onboardingDone) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .safeDrawingPadding()
            ) {
                OnboardingScreen(vm)
            }
            return@SitaraTheme
        }

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val showBottomBar = tabs.any { it.route == currentRoute }
        val accent = LocalSitaraAccent.current

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(21.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        tab.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = accent,
                                    selectedTextColor = accent,
                                    indicatorColor = accent.copy(alpha = 0.12f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable("home") { HomeScreen(vm, navController) }
                composable("chat") { ChatScreen(vm, navController) }
                composable("memory") { MemoryScreen(vm) }
                composable("abilities") { AbilitiesScreen(vm, navController) }
                composable("settings") { SettingsScreen(vm, navController) }
                composable("routines") { RoutinesScreen(vm, navController) }
                composable("providers") { ProvidersScreen(vm, navController) }
                composable("voice") { VoiceScreen(vm, navController) }
                composable("companion") { CompanionScreen(vm, navController) }
                composable("agent") { AgentScreen(vm, navController) }
                composable("safety") { SafetyScreen(vm, navController) }
                composable("privacy") { PrivacyScreen(vm, navController) }
                composable("appearance") { AppearanceScreen(vm, navController) }
                composable("storage") { StorageScreen(vm, navController) }
                composable("about") { AboutScreen(vm, navController) }
            }
        }
    }
}

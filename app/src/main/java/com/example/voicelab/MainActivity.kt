package com.example.voicelab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.voicelab.ui.HomeScreen
import com.example.voicelab.ui.SettingsScreen
import com.example.voicelab.ui.components.AnimatedAuroraBackground
import com.example.voicelab.ui.reel.ReelGeneratorScreen
import com.example.voicelab.ui.theme.VoiceLabTheme
import com.example.voicelab.viewmodel.ReelViewModel
import com.example.voicelab.viewmodel.VoiceViewModel

class MainActivity : ComponentActivity() {
    
    // Lazy initialize the ViewModels
    private val voiceViewModel: VoiceViewModel by viewModels()
    private val reelViewModel: ReelViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VoiceLabTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppBackground {
                        AppNavigation(voiceViewModel, reelViewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigation(voiceViewModel: VoiceViewModel, reelViewModel: ReelViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = voiceViewModel,
                onNavigateToSettings = { navController.navigate("settings") },
            ) {
                navController.navigate("reel_generator")
            }
        }
        composable("settings") {
            SettingsScreen(
                viewModel = voiceViewModel,
            ) {
                navController.popBackStack()
            }
        }
        composable("reel_generator") {
            ReelGeneratorScreen(
                viewModel = reelViewModel,
            ) {
                navController.popBackStack()
            }
        }
    }
}

@Composable
private fun AppBackground(content: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    // Keep a subtle static wash behind the animated aurora.
    val bg = Brush.radialGradient(
        colors = listOf(
            c.primary.copy(alpha = 0.10f),
            c.secondary.copy(alpha = 0.06f),
            c.background,
        ),
        radius = 1200f,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(16.dp),
    ) {
        AnimatedAuroraBackground(modifier = Modifier.fillMaxSize())
        content()
    }
}

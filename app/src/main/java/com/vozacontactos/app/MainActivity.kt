package com.vozacontactos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vozacontactos.presentation.navigation.NavRoutes
import com.vozacontactos.presentation.screen.help.HelpScreen
import com.vozacontactos.presentation.screen.history.HistoryScreen
import com.vozacontactos.presentation.screen.home.HomeScreen
import com.vozacontactos.presentation.screen.onboarding.OnboardingScreen
import com.vozacontactos.presentation.screen.permissions.PermissionsScreen
import com.vozacontactos.presentation.screen.preview.ContactPreviewScreen
import com.vozacontactos.presentation.screen.settings.SettingsScreen
import com.vozacontactos.presentation.screen.splash.SplashScreen
import com.vozacontactos.presentation.screen.voice.VoiceCaptureScreen
import com.vozacontactos.presentation.state.VoiceUiState
import com.vozacontactos.presentation.viewmodel.VoiceViewModel
import com.vozacontactos.ui.theme.VozAContactosTheme

class MainActivity : ComponentActivity() {
    private val container by lazy { AppContainer(applicationContext) }
    private val viewModel by viewModels<VoiceViewModel> {
        VoiceViewModel.Factory(
            VoiceViewModel.Factory.Deps(
                container.speechRepository,
                container.historyRepository,
                container.parserUseCase,
                container.validatorUseCase,
                container.duplicateUseCase,
                container.saveContactUseCase
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VozAContactosTheme {
                val navController = rememberNavController()
                val state by viewModel.uiState.collectAsState()

                NavHost(navController = navController, startDestination = NavRoutes.Splash) {
                    composable(NavRoutes.Splash) { SplashScreen(); navController.navigate(NavRoutes.Onboarding) }
                    composable(NavRoutes.Onboarding) { OnboardingScreen { navController.navigate(NavRoutes.Permissions) } }
                    composable(NavRoutes.Permissions) { PermissionsScreen { navController.navigate(NavRoutes.Home) } }
                    composable(NavRoutes.Home) {
                        HomeScreen(
                            onStartVoice = { navController.navigate(NavRoutes.VoiceCapture) },
                            onHistory = { navController.navigate(NavRoutes.History) },
                            onSettings = { navController.navigate(NavRoutes.Settings) },
                            onHelp = { navController.navigate(NavRoutes.Help) }
                        )
                    }
                    composable(NavRoutes.VoiceCapture) {
                        val listening = state is VoiceUiState.Listening
                        val transcript = when (state) {
                            is VoiceUiState.Transcribed -> (state as VoiceUiState.Transcribed).text
                            is VoiceUiState.Error -> (state as VoiceUiState.Error).message
                            else -> ""
                        }
                        VoiceCaptureScreen(transcript, listening, onStart = viewModel::startListening, onStop = viewModel::stopListening)
                        if (state is VoiceUiState.Preview) navController.navigate(NavRoutes.ContactPreview)
                    }
                    composable(NavRoutes.ContactPreview) {
                        val preview = state as? VoiceUiState.Preview
                        preview?.let { ContactPreviewScreen(it.draft, viewModel::saveDraft) }
                    }
                    composable(NavRoutes.History) { HistoryScreen(emptyList()) {} }
                    composable(NavRoutes.Settings) { SettingsScreen(container.contactRepository.isSimSaveSupported()) }
                    composable(NavRoutes.Help) { HelpScreen() }
                }
            }
        }
    }
}

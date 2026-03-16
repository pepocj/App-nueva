package com.vozacontactos.presentation.screen.settings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable fun SettingsScreen(simSupported: Boolean) { Text(if (simSupported) "SIM soportada" else "SIM no soportada") }

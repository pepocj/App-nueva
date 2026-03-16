package com.vozacontactos.presentation.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.vozacontactos.presentation.components.PrimaryVoiceButton

@Composable
fun HomeScreen(onStartVoice: () -> Unit, onHistory: () -> Unit, onSettings: () -> Unit, onHelp: () -> Unit) {
    Column {
        Text("Crear contactos por voz")
        PrimaryVoiceButton("Hablar ahora", onStartVoice)
    }
}

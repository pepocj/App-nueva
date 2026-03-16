package com.vozacontactos.presentation.screen.voice

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.vozacontactos.presentation.components.PrimaryVoiceButton

@Composable
fun VoiceCaptureScreen(transcript: String, listening: Boolean, onStart: () -> Unit, onStop: () -> Unit) {
    Column {
        Text(if (listening) "Escuchando" else "Listo")
        Text(transcript)
        PrimaryVoiceButton(if (listening) "Detener" else "Hablar", if (listening) onStop else onStart)
    }
}

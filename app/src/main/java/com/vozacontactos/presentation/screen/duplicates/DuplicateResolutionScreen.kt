package com.vozacontactos.presentation.screen.duplicates

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.vozacontactos.domain.model.DuplicateCandidate
import com.vozacontactos.presentation.components.PrimaryVoiceButton

@Composable
fun DuplicateResolutionScreen(
    duplicates: List<DuplicateCandidate>,
    onSaveNew: () -> Unit,
    onCancel: () -> Unit
) {
    Column {
        Text("Posible duplicado")
        duplicates.forEach { Text("${it.displayName}: ${it.matchingReason}") }
        PrimaryVoiceButton("Guardar como nuevo", onSaveNew)
        PrimaryVoiceButton("Cancelar", onCancel)
    }
}

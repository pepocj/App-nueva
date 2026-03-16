package com.vozacontactos.presentation.screen.history

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.vozacontactos.domain.model.HistoryEntry

@Composable
fun HistoryScreen(entries: List<HistoryEntry>, onClear: () -> Unit) {
    Column {
        Text("Historial")
        entries.forEach { Text("${it.spokenText} - ${it.status}") }
    }
}

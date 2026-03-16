package com.vozacontactos.presentation.screen.preview

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.presentation.components.PrimaryVoiceButton

@Composable
fun ContactPreviewScreen(draft: ContactDraft, onSave: (ContactDraft) -> Unit) {
    val name = remember { mutableStateOf(draft.fullName) }
    Column {
        Text("Vista previa editable")
        OutlinedTextField(value = name.value, onValueChange = { name.value = it }, label = { Text("Nombre") })
        PrimaryVoiceButton("Guardar", onClick = { onSave(draft.copy(fullName = name.value)) })
    }
}

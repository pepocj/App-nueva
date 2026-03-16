package com.vozacontactos.presentation.state

import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.domain.model.DuplicateCandidate

sealed interface VoiceUiState {
    data object Idle : VoiceUiState
    data object Listening : VoiceUiState
    data class Transcribed(val text: String) : VoiceUiState
    data class Preview(val draft: ContactDraft, val duplicates: List<DuplicateCandidate> = emptyList()) : VoiceUiState
    data class Error(val message: String) : VoiceUiState
    data class Saved(val contactId: Long) : VoiceUiState
}

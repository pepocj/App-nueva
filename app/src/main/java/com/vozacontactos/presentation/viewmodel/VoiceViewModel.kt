package com.vozacontactos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.domain.model.HistoryEntry
import com.vozacontactos.domain.model.HistoryStatus
import com.vozacontactos.domain.repository.HistoryRepository
import com.vozacontactos.domain.repository.SpeechRepository
import com.vozacontactos.domain.repository.SpeechState
import com.vozacontactos.domain.usecase.DetectDuplicatesUseCase
import com.vozacontactos.domain.usecase.ParseVoiceInputUseCase
import com.vozacontactos.domain.usecase.SaveContactUseCase
import com.vozacontactos.domain.usecase.ValidateDraftUseCase
import com.vozacontactos.presentation.state.VoiceUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant

class VoiceViewModel(
    private val speechRepository: SpeechRepository,
    private val historyRepository: HistoryRepository,
    private val parseVoiceInputUseCase: ParseVoiceInputUseCase,
    private val validateDraftUseCase: ValidateDraftUseCase,
    private val detectDuplicatesUseCase: DetectDuplicatesUseCase,
    private val saveContactUseCase: SaveContactUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<VoiceUiState>(VoiceUiState.Idle)
    val uiState: StateFlow<VoiceUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            speechRepository.states().collect { state ->
                when (state) {
                    is SpeechState.Error -> _uiState.value = VoiceUiState.Error(state.message)
                    is SpeechState.Final -> onSpeechFinal(state.text)
                    SpeechState.Idle -> _uiState.value = VoiceUiState.Idle
                    SpeechState.Listening -> _uiState.value = VoiceUiState.Listening
                    is SpeechState.Partial -> _uiState.value = VoiceUiState.Transcribed(state.text)
                }
            }
        }
    }

    fun startListening() = speechRepository.startListening()
    fun stopListening() = speechRepository.stopListening()

    private fun onSpeechFinal(text: String) {
        if (text.isBlank()) {
            _uiState.value = VoiceUiState.Error("No se detectó texto de voz")
            return
        }
        viewModelScope.launch {
            val draft = parseVoiceInputUseCase(text)
            if (!validateDraftUseCase(draft)) {
                _uiState.value = VoiceUiState.Error("Falta nombre o número válido")
                historyRepository.insert(
                    HistoryEntry(
                        spokenText = text,
                        parsedSummary = draft.fullName,
                        createdAt = Instant.now(),
                        status = HistoryStatus.ERROR,
                        errorMessage = "Parseo insuficiente"
                    )
                )
                return@launch
            }
            val duplicates = detectDuplicatesUseCase(draft)
            _uiState.value = VoiceUiState.Preview(draft, duplicates)
        }
    }

    fun saveDraft(draft: ContactDraft) {
        viewModelScope.launch {
            saveContactUseCase(draft)
                .onSuccess {
                    _uiState.value = VoiceUiState.Saved(it)
                    historyRepository.insert(
                        HistoryEntry(0, draft.fullName, draft.toString(), Instant.now(), HistoryStatus.SAVED)
                    )
                }
                .onFailure {
                    _uiState.value = VoiceUiState.Error("Error al guardar contacto")
                }
        }
    }

    class Factory(private val deps: Deps) : ViewModelProvider.Factory {
        data class Deps(
            val speechRepository: SpeechRepository,
            val historyRepository: HistoryRepository,
            val parseUseCase: ParseVoiceInputUseCase,
            val validateUseCase: ValidateDraftUseCase,
            val detectDuplicatesUseCase: DetectDuplicatesUseCase,
            val saveContactUseCase: SaveContactUseCase
        )

        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VoiceViewModel(
                deps.speechRepository,
                deps.historyRepository,
                deps.parseUseCase,
                deps.validateUseCase,
                deps.detectDuplicatesUseCase,
                deps.saveContactUseCase
            ) as T
        }
    }
}

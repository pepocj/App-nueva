package com.vozacontactos.domain.repository

import kotlinx.coroutines.flow.Flow

sealed interface SpeechState {
    data object Idle : SpeechState
    data object Listening : SpeechState
    data class Partial(val text: String) : SpeechState
    data class Final(val text: String) : SpeechState
    data class Error(val message: String) : SpeechState
}

interface SpeechRepository {
    fun states(): Flow<SpeechState>
    fun startListening()
    fun stopListening()
}

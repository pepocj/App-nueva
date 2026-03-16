package com.vozacontactos.domain.usecase

import com.vozacontactos.data.parser.VoiceContactParser
import com.vozacontactos.domain.model.ContactDraft

class ParseVoiceInputUseCase(private val parser: VoiceContactParser) {
    operator fun invoke(text: String): ContactDraft = parser.parse(text)
}

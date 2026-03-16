package com.vozacontactos.app

import android.content.Context
import androidx.room.Room
import com.vozacontactos.data.contacts.AndroidContactRepository
import com.vozacontactos.data.local.room.AppDatabase
import com.vozacontactos.data.parser.VoiceContactParser
import com.vozacontactos.data.repository.HistoryRepositoryImpl
import com.vozacontactos.data.speech.AndroidSpeechRepository
import com.vozacontactos.domain.usecase.DetectDuplicatesUseCase
import com.vozacontactos.domain.usecase.ParseVoiceInputUseCase
import com.vozacontactos.domain.usecase.SaveContactUseCase
import com.vozacontactos.domain.usecase.ValidateDraftUseCase

class AppContainer(context: Context) {
    private val db = Room.databaseBuilder(context, AppDatabase::class.java, "voz_contactos.db").build()

    val contactRepository = AndroidContactRepository(context)
    val historyRepository = HistoryRepositoryImpl(db.historyDao())
    val speechRepository = AndroidSpeechRepository(context)

    val parserUseCase = ParseVoiceInputUseCase(VoiceContactParser())
    val validatorUseCase = ValidateDraftUseCase()
    val duplicateUseCase = DetectDuplicatesUseCase(contactRepository)
    val saveContactUseCase = SaveContactUseCase(contactRepository)
}

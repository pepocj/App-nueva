package com.vozacontactos.domain.usecase

import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.domain.repository.ContactRepository

class SaveContactUseCase(private val repository: ContactRepository) {
    suspend operator fun invoke(draft: ContactDraft): Result<Long> = repository.saveContact(draft)
}

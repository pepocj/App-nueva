package com.vozacontactos.domain.usecase

import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.domain.model.DuplicateCandidate
import com.vozacontactos.domain.repository.ContactRepository

class DetectDuplicatesUseCase(private val repository: ContactRepository) {
    suspend operator fun invoke(draft: ContactDraft): List<DuplicateCandidate> = repository.findDuplicates(draft)
}

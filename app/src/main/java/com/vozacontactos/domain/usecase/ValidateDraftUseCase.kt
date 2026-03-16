package com.vozacontactos.domain.usecase

import com.vozacontactos.data.validator.ContactValidator
import com.vozacontactos.domain.model.ContactDraft

class ValidateDraftUseCase {
    operator fun invoke(draft: ContactDraft): Boolean = ContactValidator.isValidForSave(draft)
}

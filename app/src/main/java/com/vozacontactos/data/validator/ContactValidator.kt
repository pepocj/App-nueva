package com.vozacontactos.data.validator

import android.util.Patterns
import com.vozacontactos.domain.model.ContactDraft

object ContactValidator {
    fun isValidForSave(draft: ContactDraft): Boolean {
        val hasName = draft.fullName.isNotBlank() || draft.firstName.isNotBlank()
        val hasPhone = draft.phones.isNotEmpty()
        val emailsValid = draft.emails.all { Patterns.EMAIL_ADDRESS.matcher(it).matches() }
        return hasName && hasPhone && emailsValid
    }
}

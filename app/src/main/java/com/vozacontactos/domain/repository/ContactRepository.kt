package com.vozacontactos.domain.repository

import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.domain.model.DuplicateCandidate

interface ContactRepository {
    suspend fun findDuplicates(draft: ContactDraft): List<DuplicateCandidate>
    suspend fun saveContact(draft: ContactDraft): Result<Long>
    suspend fun updateContact(contactId: Long, draft: ContactDraft): Result<Unit>
    fun isSimSaveSupported(): Boolean
}

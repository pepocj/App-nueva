package com.vozacontactos

import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.domain.model.DuplicateCandidate
import com.vozacontactos.domain.repository.ContactRepository
import com.vozacontactos.domain.usecase.DetectDuplicatesUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DuplicateDetectionUseCaseTest {
    @Test
    fun devuelve_duplicados_del_repo() = runTest {
        val repo = object : ContactRepository {
            override suspend fun findDuplicates(draft: ContactDraft): List<DuplicateCandidate> = listOf(DuplicateCandidate(1, "Carlos", "Coincidencia exacta"))
            override suspend fun saveContact(draft: ContactDraft) = Result.success(1L)
            override suspend fun updateContact(contactId: Long, draft: ContactDraft) = Result.success(Unit)
            override fun isSimSaveSupported() = false
        }
        val result = DetectDuplicatesUseCase(repo)(ContactDraft())
        assertEquals(1, result.size)
    }
}

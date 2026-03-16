package com.vozacontactos.domain.model

import java.time.Instant

enum class PhoneType { MOBILE, HOME, WORK, OTHER }

data class PhoneNumber(val number: String, val type: PhoneType)

data class ContactDraft(
    val firstName: String = "",
    val lastName: String = "",
    val fullName: String = "",
    val phones: List<PhoneNumber> = emptyList(),
    val emails: List<String> = emptyList(),
    val company: String = "",
    val jobTitle: String = "",
    val address: String = "",
    val notes: String = ""
)

data class DuplicateCandidate(
    val contactId: Long,
    val displayName: String,
    val matchingReason: String
)

enum class HistoryStatus { SAVED, CANCELED, ERROR }

data class HistoryEntry(
    val id: Long = 0,
    val spokenText: String,
    val parsedSummary: String,
    val createdAt: Instant,
    val status: HistoryStatus,
    val errorMessage: String? = null
)

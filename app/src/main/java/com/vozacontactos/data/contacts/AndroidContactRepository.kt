package com.vozacontactos.data.contacts

import android.content.ContentProviderOperation
import android.content.Context
import android.provider.ContactsContract
import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.domain.model.DuplicateCandidate
import com.vozacontactos.domain.model.PhoneType
import com.vozacontactos.domain.repository.ContactRepository

class AndroidContactRepository(private val context: Context) : ContactRepository {
    override suspend fun findDuplicates(draft: ContactDraft): List<DuplicateCandidate> {
        val duplicates = mutableListOf<DuplicateCandidate>()
        val resolver = context.contentResolver
        draft.phones.forEach { phone ->
            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                "${ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER} = ? OR ${ContactsContract.CommonDataKinds.Phone.NUMBER} = ?",
                arrayOf(phone.number, phone.number),
                null
            )?.use { c ->
                while (c.moveToNext()) {
                    duplicates += DuplicateCandidate(
                        contactId = c.getLong(0),
                        displayName = c.getString(1) ?: "",
                        matchingReason = "Coincidencia exacta de teléfono"
                    )
                }
            }
        }
        return duplicates.distinctBy { it.contactId }
    }

    override suspend fun saveContact(draft: ContactDraft): Result<Long> = runCatching {
        val ops = mutableListOf<ContentProviderOperation>()
        ops += ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
            .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
            .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
            .build()

        ops += ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
            .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
            .withValue(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME, draft.firstName)
            .withValue(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME, draft.lastName)
            .build()

        draft.phones.forEach { phone ->
            ops += ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phone.number)
                .withValue(ContactsContract.CommonDataKinds.Phone.TYPE, phone.toAndroidType())
                .build()
        }

        draft.emails.forEach { email ->
            ops += ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email)
                .withValue(ContactsContract.CommonDataKinds.Email.TYPE, ContactsContract.CommonDataKinds.Email.TYPE_WORK)
                .build()
        }

        if (draft.company.isNotBlank() || draft.jobTitle.isNotBlank()) {
            ops += ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Organization.COMPANY, draft.company)
                .withValue(ContactsContract.CommonDataKinds.Organization.TITLE, draft.jobTitle)
                .build()
        }

        if (draft.notes.isNotBlank()) {
            ops += ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Note.NOTE, draft.notes)
                .build()
        }

        if (draft.address.isNotBlank()) {
            ops += ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.StructuredPostal.FORMATTED_ADDRESS, draft.address)
                .build()
        }

        context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
        1L
    }

    override suspend fun updateContact(contactId: Long, draft: ContactDraft): Result<Unit> = runCatching {
        context.contentResolver.delete(
            ContactsContract.RawContacts.CONTENT_URI,
            "${ContactsContract.RawContacts.CONTACT_ID}=?",
            arrayOf(contactId.toString())
        )
        saveContact(draft).getOrThrow()
        Unit
    }

    override fun isSimSaveSupported(): Boolean = false

    private fun PhoneType.toAndroidType(): Int = when (this) {
        PhoneType.MOBILE -> ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE
        PhoneType.HOME -> ContactsContract.CommonDataKinds.Phone.TYPE_HOME
        PhoneType.WORK -> ContactsContract.CommonDataKinds.Phone.TYPE_WORK
        PhoneType.OTHER -> ContactsContract.CommonDataKinds.Phone.TYPE_OTHER
    }
}

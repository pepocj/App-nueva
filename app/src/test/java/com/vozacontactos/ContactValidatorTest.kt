package com.vozacontactos

import com.vozacontactos.data.validator.ContactValidator
import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.domain.model.PhoneNumber
import com.vozacontactos.domain.model.PhoneType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactValidatorTest {
    @Test
    fun invalido_sin_telefono() {
        val draft = ContactDraft(firstName = "Ana")
        assertFalse(ContactValidator.isValidForSave(draft))
    }

    @Test
    fun valido_con_nombre_y_telefono() {
        val draft = ContactDraft(firstName = "Ana", phones = listOf(PhoneNumber("3001231234", PhoneType.MOBILE)))
        assertTrue(ContactValidator.isValidForSave(draft))
    }
}

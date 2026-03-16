package com.vozacontactos

import com.vozacontactos.data.parser.VoiceContactParser
import com.vozacontactos.domain.model.PhoneType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceContactParserTest {
    private val parser = VoiceContactParser()

    @Test
    fun parse_nombre_y_telefono() {
        val draft = parser.parse("Guardar a María López con número 3105558899")
        assertEquals("María", draft.firstName)
        assertEquals("López", draft.lastName)
        assertEquals("3105558899", draft.phones.first().number)
    }

    @Test
    fun parse_email_y_tipo_movil() {
        val draft = parser.parse("Carlos Gómez celular 3001234567 correo carlos@gmail.com")
        assertEquals(PhoneType.MOBILE, draft.phones.first().type)
        assertTrue(draft.emails.contains("carlos@gmail.com"))
    }
}

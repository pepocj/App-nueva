package com.vozacontactos

import com.vozacontactos.core.utils.PhoneNormalizer
import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneNormalizerTest {
    @Test
    fun normaliza_espacios_y_guiones() {
        assertEquals("+573001112233", PhoneNormalizer.normalize("+57 300-111-2233"))
    }
}

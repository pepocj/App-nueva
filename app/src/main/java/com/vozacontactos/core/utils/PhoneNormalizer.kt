package com.vozacontactos.core.utils

object PhoneNormalizer {
    fun normalize(raw: String): String = raw.filter { it.isDigit() || it == '+' }.replace(" ", "")
}

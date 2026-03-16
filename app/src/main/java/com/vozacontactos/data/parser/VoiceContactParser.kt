package com.vozacontactos.data.parser

import com.vozacontactos.core.utils.PhoneNormalizer
import com.vozacontactos.domain.model.ContactDraft
import com.vozacontactos.domain.model.PhoneNumber
import com.vozacontactos.domain.model.PhoneType

class VoiceContactParser {
    private val emailRegex = Regex("[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+")
    private val phoneRegex = Regex("(?<!\\w)(?:\\+?\\d[\\d\\s-]{6,}\\d)")

    fun parse(text: String): ContactDraft {
        val cleaned = text.trim().replace(Regex("\\s+"), " ")
        val emails = emailRegex.findAll(cleaned).map { it.value.lowercase() }.toList()
        val phones = extractPhones(cleaned)
        val name = extractName(cleaned, phones.map { it.number }, emails)
        return ContactDraft(
            firstName = name.first,
            lastName = name.second,
            fullName = listOf(name.first, name.second).filter { it.isNotBlank() }.joinToString(" "),
            phones = phones,
            emails = emails,
            company = extractValue(cleaned, listOf("empresa")),
            jobTitle = extractValue(cleaned, listOf("cargo")),
            address = extractValue(cleaned, listOf("dirección", "direccion")),
            notes = extractValue(cleaned, listOf("nota"))
        )
    }

    private fun extractPhones(text: String): List<PhoneNumber> {
        return phoneRegex.findAll(text).map { match ->
            val chunk = match.value
            val type = when {
                hasKeywordNear(text, chunk, listOf("móvil", "movil", "celular")) -> PhoneType.MOBILE
                hasKeywordNear(text, chunk, listOf("casa")) -> PhoneType.HOME
                hasKeywordNear(text, chunk, listOf("trabajo")) -> PhoneType.WORK
                else -> PhoneType.OTHER
            }
            PhoneNumber(PhoneNormalizer.normalize(chunk), type)
        }.distinctBy { it.number }.toList()
    }

    private fun hasKeywordNear(text: String, phoneChunk: String, keys: List<String>): Boolean {
        val idx = text.indexOf(phoneChunk)
        if (idx < 0) return false
        val window = text.substring(maxOf(0, idx - 25), idx).lowercase()
        return keys.any { window.contains(it) }
    }

    private fun extractName(text: String, phoneNumbers: List<String>, emails: List<String>): Pair<String, String> {
        var base = text
            .replace(Regex("(?i)guardar|guarda|crea|añade|nuevo contacto|contacto|con|numero|número|celular|móvil|movil|correo|email|empresa|nota|cargo|dirección|direccion|y|casa|trabajo"), " ")
        phoneNumbers.forEach { base = base.replace(it, " ") }
        emails.forEach { base = base.replace(it, " ", ignoreCase = true) }
        val tokens = base.trim().replace(Regex("\\s+"), " ").split(" ").filter { it.isNotBlank() }
        val first = tokens.firstOrNull().orEmpty().replaceFirstChar { it.titlecase() }
        val last = tokens.drop(1).joinToString(" ").replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        return first to last
    }

    private fun extractValue(text: String, keys: List<String>): String {
        val lowered = text.lowercase()
        for (key in keys) {
            val idx = lowered.indexOf(key)
            if (idx >= 0) {
                val start = idx + key.length
                return text.substring(start).split(",", " y ").first().trim()
            }
        }
        return ""
    }
}

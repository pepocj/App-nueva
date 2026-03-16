package com.vozacontactos.core.errors

sealed class AppError(open val message: String) {
    data class PermissionDenied(override val message: String) : AppError(message)
    data class SpeechError(override val message: String) : AppError(message)
    data class ParseError(override val message: String) : AppError(message)
    data class ValidationError(override val message: String) : AppError(message)
    data class ContactSaveError(override val message: String) : AppError(message)
    data class ProviderUnavailable(override val message: String) : AppError(message)
}

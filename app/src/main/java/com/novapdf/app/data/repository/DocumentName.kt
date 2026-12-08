package com.novapdf.app.data.repository

/** Normalizes a user-defined display name without changing the original file. */
fun normalizePdfDisplayName(rawName: String): String {
    val cleaned = rawName.trim()
        .replace(Regex("[\\/:*?\"<>|]"), "_")
        .replace(Regex("\\s+"), " ")
        .trim('.', ' ')
    require(cleaned.isNotBlank()) { "El nombre no puede estar vacío." }
    require(cleaned.length <= 116) { "El nombre es demasiado largo (máximo 116 caracteres antes de .pdf)." }
    return if (cleaned.endsWith(".pdf", ignoreCase = true)) cleaned else "$cleaned.pdf"
}

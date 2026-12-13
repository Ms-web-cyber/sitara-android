package com.sitara.assistant.util

/**
 * Honest, local capture of the user's explicit "remember this" phrasing.
 *
 * Sitara never guesses what is worth remembering. Only clear instruction
 * patterns are stored, and the rest of the sentence is kept verbatim so the
 * user can see exactly what went into memory.
 */
object MemoryCapture {

    private val instruction = listOf(
        Regex("(?i)^(?:please\\s+)?remember(?:\\s+that)?[:\\s]+(.+)"),
        Regex("(?i)^(?:please\\s+)?note that[:\\s]+(.+)"),
        Regex("(?i)^(?:please\\s+)?save this[:\\s]+(.+)"),
        Regex("(?i)\\byaad rakho(?:\\s+ki)?[:\\s]+(.+)"),
        Regex("(?i)\\byaad rakhna(?:\\s+ki)?[:\\s]+(.+)")
    )

    private val name = listOf(
        Regex("(?i)\\bmera naam\\s+(.+?)\\s*hai\\b"),
        Regex("(?i)\\bmy name is\\s+([^,.!;?]+)")
    )

    /** Returns the memory text, or null when the sentence is not an instruction. */
    fun extract(text: String): String? {
        val line = text.trim()
        if (line.length < 4) return null

        name.firstNotNullOfOrNull { it.find(line) }?.let { match ->
            val value = match.groupValues[1]
                .trim()
                .trim(',', '.', '!', '?', '-', ':', ';')
            if (value.isNotBlank()) return "User name: ${value.take(40)}."
            return null
        }

        instruction.firstNotNullOfOrNull { it.find(line) }?.let { match ->
            val fact = match.groupValues[1]
                .trim()
                .trim(',', '.', '!', '?', '-', ':', ';')
                .replace(Regex("\\s{2,}"), " ")
            if (fact.length < 3) return null
            if (fact.lowercase() in setOf("that", "this", "it", "ki", "ke")) return null
            return fact.take(400)
        }

        return null
    }
}

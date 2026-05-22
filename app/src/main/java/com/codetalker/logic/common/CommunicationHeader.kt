package com.codetalker.logic.common

/**
 * Handles metadata headers for 'Code Talker' communications.
 * Format: CT[Version]|[CipherType]|[Metadata]|Payload
 */
object CommunicationHeader {
    private const val MAGIC = "CT"
    private const val VERSION = "1"

    enum class CipherType {
        MORSE, ENIGMA, CAESAR, REPLACEMENT
    }

    /**
     * Wraps a message with a metadata header.
     */
    fun wrap(cipherType: CipherType, metadata: String, payload: String): String {
        return "$MAGIC$VERSION|${cipherType.name}|$metadata|$payload"
    }

    /**
     * Parses a message and returns the header info and payload.
     */
    fun parse(input: String): HeaderResult? {
        if (!input.startsWith(MAGIC)) return null
        
        val parts = input.split("|", limit = 4)
        if (parts.size < 4) return null

        val version = parts[0].removePrefix(MAGIC)
        val type = try { CipherType.valueOf(parts[1]) } catch (e: Exception) { return null }
        val metadata = parts[2]
        val payload = parts[3]

        return HeaderResult(version, type, metadata, payload)
    }

    data class HeaderResult(
        val version: String,
        val type: CipherType,
        val metadata: String,
        val payload: String
    )
}

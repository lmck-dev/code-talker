package com.codetalker.logic.language

/**
 * Represents a language or encoding system the translator can work with.
 *
 * Tier 0 – PlainText: identity transform (English pivot)
 * Tier 1 – CharacterLanguage: char-by-char codec, fully offline
 * Tier 2 – VocabularyLanguage: word-level dictionary, gaps handled by Translator
 * Tier 3 – CipherLanguage: stateful cipher (Enigma), offline
 */
sealed class Language {
    abstract val id: String
    abstract val displayName: String
    abstract val tier: Int

    object PlainText : Language() {
        override val id = "plain_text"
        override val displayName = "Plain Text"
        override val tier = 0
    }

    data class CharacterLanguage(
        override val id: String,
        override val displayName: String,
        val encode: (String) -> String,
        val decode: (String) -> String
    ) : Language() {
        override val tier = 1
    }

    data class VocabularyLanguage(
        override val id: String,
        override val displayName: String,
        val assetPath: String
    ) : Language() {
        override val tier = 2
    }

    data class CipherLanguage(
        override val id: String,
        override val displayName: String,
        val encode: (String) -> String,
        val decode: (String) -> String
    ) : Language() {
        override val tier = 3
    }
}

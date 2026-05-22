package com.codetalker.logic.language

object Tokenizer {
    /** Word-level tokenization for vocabulary languages. Preserves punctuation as separate tokens. */
    fun tokenizeWords(input: String): List<String> =
        input.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }

    /** Character-level tokenization for character languages. */
    fun tokenizeChars(input: String): List<String> =
        input.map { it.toString() }

    /** Reassemble word tokens back into a string. */
    fun joinWords(tokens: List<String>): String = tokens.joinToString(" ")
}

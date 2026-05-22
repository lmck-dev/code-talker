package com.codetalker.ai

import com.codetalker.logic.language.Language

interface Translator {
    suspend fun fillGaps(
        missingWords: List<String>,
        sourceLang: Language,
        targetLang: Language,
        knownEntries: Map<String, String>
    ): Map<String, String>

    suspend fun reconstructGrammar(
        tokens: List<String>,
        targetLang: Language
    ): String
}

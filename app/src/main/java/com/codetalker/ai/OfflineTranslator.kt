package com.codetalker.ai

import com.codetalker.logic.language.Language
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fallback translator used when no API key is configured.
 * Returns gap words in brackets so the user can see what couldn't be translated.
 */
@Singleton
class OfflineTranslator @Inject constructor() : Translator {

    override suspend fun fillGaps(
        missingWords: List<String>,
        sourceLang: Language,
        targetLang: Language,
        knownEntries: Map<String, String>
    ): Map<String, String> = missingWords.associateWith { "[$it]" }

    override suspend fun reconstructGrammar(
        tokens: List<String>,
        targetLang: Language
    ): String = tokens.joinToString(" ")
}

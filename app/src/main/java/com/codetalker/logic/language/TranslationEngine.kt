package com.codetalker.logic.language

import android.content.Context
import com.codetalker.ai.Translator
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class TranslationResult(
    val output: String,
    val usedApi: Boolean = false,
    val missingCount: Int = 0
)

@Singleton
class TranslationEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val translator: Translator
) {
    private val dictionaryCache = mutableMapOf<String, Map<String, String>>()

    suspend fun translate(
        input: String,
        source: Language,
        target: Language,
        isReverse: Boolean
    ): TranslationResult {
        if (input.isBlank()) return TranslationResult("")

        // Identity: either side is PlainText to the same language
        if (source == target) return TranslationResult(input)

        // Determine effective encode/decode direction
        val effectiveSource = if (isReverse) target else source
        val effectiveTarget = if (isReverse) source else target

        return when {
            effectiveSource == Language.PlainText -> encodeToLanguage(input, effectiveTarget)
            effectiveTarget == Language.PlainText -> decodeFromLanguage(input, effectiveSource)
            else -> pivotThroughEnglish(input, effectiveSource, effectiveTarget)
        }
    }

    private suspend fun encodeToLanguage(input: String, target: Language): TranslationResult =
        when (target) {
            is Language.CharacterLanguage -> TranslationResult(target.encode(input))
            is Language.CipherLanguage    -> TranslationResult(target.encode(input))
            is Language.VocabularyLanguage -> translateVocabulary(input, Language.PlainText, target)
            Language.PlainText -> TranslationResult(input)
        }

    private suspend fun decodeFromLanguage(input: String, source: Language): TranslationResult =
        when (source) {
            is Language.CharacterLanguage -> TranslationResult(source.decode(input))
            is Language.CipherLanguage    -> TranslationResult(source.decode(input))
            is Language.VocabularyLanguage -> translateVocabulary(input, source, Language.PlainText)
            Language.PlainText -> TranslationResult(input)
        }

    private suspend fun pivotThroughEnglish(
        input: String,
        source: Language,
        target: Language
    ): TranslationResult {
        val toEnglish = decodeFromLanguage(input, source)
        val toTarget  = encodeToLanguage(toEnglish.output, target)
        return toTarget.copy(usedApi = toEnglish.usedApi || toTarget.usedApi)
    }

    private suspend fun translateVocabulary(
        input: String,
        source: Language,
        target: Language
    ): TranslationResult {
        val vocabLang = (if (source is Language.VocabularyLanguage) source else target)
            as Language.VocabularyLanguage
        val dictionary = loadDictionary(vocabLang.assetPath)
        val isEncoding = target is Language.VocabularyLanguage

        val tokens = Tokenizer.tokenizeWords(input)
        val hits = mutableListOf<String>()
        val misses = mutableListOf<String>()

        tokens.forEach { word ->
            val key = word.lowercase().trimEnd('.', ',', '!', '?')
            val translated = if (isEncoding) dictionary[key] else dictionary.entries
                .find { it.value.equals(key, ignoreCase = true) }?.key
            if (translated != null) hits.add(translated) else misses.add(word)
        }

        if (misses.isEmpty()) {
            return TranslationResult(Tokenizer.joinWords(hits), missingCount = 0)
        }

        val filled = translator.fillGaps(misses, source, target, dictionary)
        val result = tokens.map { word ->
            val key = word.lowercase().trimEnd('.', ',', '!', '?')
            val fromDict = if (isEncoding) dictionary[key] else dictionary.entries
                .find { it.value.equals(key, ignoreCase = true) }?.key
            fromDict ?: filled[word] ?: "[$word]"
        }

        val usedApi = filled.values.none { it.startsWith("[") && it.endsWith("]") }
        return TranslationResult(
            output = Tokenizer.joinWords(result),
            usedApi = usedApi,
            missingCount = misses.size
        )
    }

    private fun loadDictionary(assetPath: String): Map<String, String> =
        dictionaryCache.getOrPut(assetPath) {
            try {
                val json = context.assets.open(assetPath).bufferedReader().readText()
                val obj = JSONObject(json).getJSONObject("entries")
                buildMap { obj.keys().forEach { key -> put(key, obj.getString(key)) } }
            } catch (e: Exception) {
                emptyMap()
            }
        }
}

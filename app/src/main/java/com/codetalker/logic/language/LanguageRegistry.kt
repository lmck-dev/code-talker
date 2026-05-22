package com.codetalker.logic.language

import android.content.Context
import com.codetalker.logic.caesar.CaesarCipher
import com.codetalker.logic.enigma.EnigmaMachine
import com.codetalker.logic.enigma.Rotor
import com.codetalker.logic.morse.MorseCodec
import com.codetalker.logic.replacement.ReplacementCipher
import com.codetalker.logic.character.BrailleCodec
import com.codetalker.logic.character.NatoCodec
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageRegistry @Inject constructor(
    @ApplicationContext private val context: Context,
    private val morseCodec: MorseCodec,
    private val caesarCipher: CaesarCipher,
    private val replacementCipher: ReplacementCipher,
    private val brailleCodec: BrailleCodec,
    private val natoCodec: NatoCodec
) {
    val languages: List<Language> by lazy { buildLanguages() }

    fun findById(id: String): Language =
        languages.find { it.id == id } ?: Language.PlainText

    private fun buildLanguages(): List<Language> = listOf(
        Language.PlainText,

        // Tier 1 — character codecs
        Language.CharacterLanguage(
            id = "morse",
            displayName = "Morse Code",
            encode = morseCodec::encode,
            decode = morseCodec::decode
        ),
        Language.CharacterLanguage(
            id = "braille",
            displayName = "Braille",
            encode = brailleCodec::encode,
            decode = brailleCodec::decode
        ),
        Language.CharacterLanguage(
            id = "nato",
            displayName = "NATO Phonetic",
            encode = natoCodec::encode,
            decode = natoCodec::decode
        ),

        // Tier 1 — configurable character ciphers (default settings)
        Language.CharacterLanguage(
            id = "caesar",
            displayName = "Caesar (shift 3)",
            encode = { caesarCipher.encode(it, 3) },
            decode = { caesarCipher.decode(it, 3) }
        ),
        Language.CharacterLanguage(
            id = "replacement",
            displayName = "Replacement",
            encode = { replacementCipher.encode(it, "ZYXWVUTSRQPONMLKJIHGFEDCBA") },
            decode = { replacementCipher.decode(it, "ZYXWVUTSRQPONMLKJIHGFEDCBA") }
        ),

        // Tier 3 — stateful cipher
        Language.CipherLanguage(
            id = "enigma",
            displayName = "Enigma",
            encode = { input -> buildEnigma().process(input) },
            decode = { input -> buildEnigma().process(input) }
        ),

        // Tier 2 — vocabulary languages (assets loaded on demand)
        Language.VocabularyLanguage(
            id = "thieves_cant",
            displayName = "Thieves' Cant",
            assetPath = "languages/thieves_cant.json"
        ),
        Language.VocabularyLanguage(
            id = "klingon",
            displayName = "Klingon",
            assetPath = "languages/klingon_en.json"
        ),
        Language.VocabularyLanguage(
            id = "sindarin",
            displayName = "Sindarin (Elvish)",
            assetPath = "languages/sindarin_en.json"
        ),
        Language.VocabularyLanguage(
            id = "dothraki",
            displayName = "Dothraki",
            assetPath = "languages/dothraki_en.json"
        ),
        Language.VocabularyLanguage(
            id = "high_valyrian",
            displayName = "High Valyrian",
            assetPath = "languages/high_valyrian_en.json"
        ),
        Language.VocabularyLanguage(
            id = "dovahzul",
            displayName = "Dovahzul (Dragon)",
            assetPath = "languages/dovahzul_en.json"
        )
    )

    private fun buildEnigma(): EnigmaMachine = EnigmaMachine(
        leftRotor   = Rotor("I",   "EKMFLGDQVZNTOWYHXUSPAIBRCJ", 'Q'),
        middleRotor = Rotor("II",  "AJDKSIRUXBLHWTMCQGZNPYFVOE", 'E'),
        rightRotor  = Rotor("III", "BDFHJLCPRTXVZNYEIWGAKMUSQO", 'V')
    )
}

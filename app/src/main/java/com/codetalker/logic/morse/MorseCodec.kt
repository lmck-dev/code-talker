package com.codetalker.logic.morse

/**
 * Robust Morse Code Encoder/Decoder using HashMap for performance.
 * Supports bi-directional conversion between plain text and Morse signal sequences.
 */
class MorseCodec {
    private val textToMorse = mapOf(
        'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
        'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
        'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
        'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
        'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
        'Z' to "--..", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
        '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.",
        '0' to "-----", ' ' to "/"
    )

    private val morseToText = textToMorse.entries.associateBy({ it.value }, { it.key })

    /**
     * Encodes plain text into Morse code string (space-separated signals).
     */
    fun encode(input: String): String {
        return input.uppercase()
            .map { char -> textToMorse[char] ?: "" }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
    }

    /**
     * Decodes Morse code string into plain text.
     * Expects space-separated signals and '/' for word boundaries.
     */
    fun decode(morse: String): String {
        return morse.split(" ")
            .map { signal -> morseToText[signal] ?: '?' }
            .joinToString("")
    }
}

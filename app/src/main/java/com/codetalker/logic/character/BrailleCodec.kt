package com.codetalker.logic.character

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Grade 1 Braille using Unicode Braille Patterns (U+2800–U+28FF).
 * Each letter/digit maps to its standard Braille dot pattern.
 */
@Singleton
class BrailleCodec @Inject constructor() {

    private val textToBraille = mapOf(
        'A' to '⠁', 'B' to '⠃', 'C' to '⠉', 'D' to '⠙', 'E' to '⠑',
        'F' to '⠋', 'G' to '⠛', 'H' to '⠓', 'I' to '⠊', 'J' to '⠚',
        'K' to '⠅', 'L' to '⠇', 'M' to '⠍', 'N' to '⠝', 'O' to '⠕',
        'P' to '⠏', 'Q' to '⠟', 'R' to '⠗', 'S' to '⠎', 'T' to '⠞',
        'U' to '⠥', 'V' to '⠧', 'W' to '⠺', 'X' to '⠭', 'Y' to '⠽',
        'Z' to '⠵',
        '1' to '⠂', '2' to '⠆', '3' to '⠒', '4' to '⠲', '5' to '⠢',
        '6' to '⠖', '7' to '⠶', '8' to '⠦', '9' to '⠔', '0' to '⠴',
        ' ' to ' '
    )

    private val brailleToText = textToBraille.entries.associateBy({ it.value }, { it.key })

    fun encode(input: String): String =
        input.uppercase().map { textToBraille[it] ?: it }.joinToString("")

    fun decode(input: String): String =
        input.map { brailleToText[it] ?: it }.joinToString("")
}

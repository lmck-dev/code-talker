package com.codetalker.logic.character

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NatoCodec @Inject constructor() {

    private val textToNato = mapOf(
        'A' to "Alpha",   'B' to "Bravo",   'C' to "Charlie", 'D' to "Delta",
        'E' to "Echo",    'F' to "Foxtrot",  'G' to "Golf",    'H' to "Hotel",
        'I' to "India",   'J' to "Juliett",  'K' to "Kilo",    'L' to "Lima",
        'M' to "Mike",    'N' to "November", 'O' to "Oscar",   'P' to "Papa",
        'Q' to "Quebec",  'R' to "Romeo",    'S' to "Sierra",  'T' to "Tango",
        'U' to "Uniform", 'V' to "Victor",   'W' to "Whiskey", 'X' to "X-ray",
        'Y' to "Yankee",  'Z' to "Zulu",
        '0' to "Zero",    '1' to "One",      '2' to "Two",     '3' to "Three",
        '4' to "Four",    '5' to "Five",     '6' to "Six",     '7' to "Seven",
        '8' to "Eight",   '9' to "Nine"
    )

    private val natoToText = textToNato.entries.associateBy(
        { it.value.uppercase() }, { it.key }
    )

    fun encode(input: String): String =
        input.uppercase()
            .map { c -> textToNato[c] ?: c.toString() }
            .joinToString(" ")

    fun decode(input: String): String =
        input.split(" ")
            .map { word -> natoToText[word.uppercase()]?.toString() ?: word }
            .joinToString("")
}

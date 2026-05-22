package com.codetalker.logic.enigma

/**
 * Enigma Rotor simulation.
 * Each rotor has a wiring permutation and a turnover notch.
 * ringSetting: shifts the internal wiring relative to the rotor's display position.
 */
class Rotor(
    val id: String,
    val wiring: String, // 26-char string e.g. "EKMFLGDQVZNTOWYHXUSPAIBRCJ"
    val notch: Char,    // Step next rotor when this char is top
    var position: Int = 0,
    var ringSetting: Int = 0
) {
    private val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

    /**
     * Maps an input character through the rotor forward (right to left).
     */
    fun forward(inputIndex: Int): Int {
        val shiftedIndex = (inputIndex + position - ringSetting + 26) % 26
        val charAtIdx = wiring[shiftedIndex]
        val outputIndex = alphabet.indexOf(charAtIdx)
        return (outputIndex - position + ringSetting + 26) % 26
    }

    /**
     * Maps an input character through the rotor backward (left to right).
     */
    fun backward(inputIndex: Int): Int {
        val shiftedIndex = (inputIndex + position - ringSetting + 26) % 26
        val char = alphabet[shiftedIndex]
        val outputIndex = wiring.indexOf(char)
        return (outputIndex - position + ringSetting + 26) % 26
    }

    /**
     * Step the rotor position.
     * Returns true if turnover notch was hit.
     */
    fun step(): Boolean {
        val isTurnover = alphabet[position] == notch
        position = (position + 1) % 26
        return isTurnover
    }
}

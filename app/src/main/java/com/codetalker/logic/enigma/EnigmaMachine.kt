package com.codetalker.logic.enigma

/**
 * Enigma Machine simulation with 3 rotors, plugboard, and reflector.
 */
class EnigmaMachine(
    private val leftRotor: Rotor,
    private val middleRotor: Rotor,
    private val rightRotor: Rotor,
    private val plugboard: Map<Char, Char> = emptyMap()
) {
    private val reflector = "YRUHQSLDPXNGOKMIEBFZCWVJAT" // Reflector B
    private val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

    /**
     * Process a single character through the machine.
     */
    fun processChar(c: Char): Char {
        if (c !in alphabet) return c

        // 1. Step Rotors (Simplified Enigma stepping logic)
        if (rightRotor.step()) {
            if (middleRotor.step()) {
                leftRotor.step()
            }
        }

        // 2. Plugboard forward
        var index = alphabet.indexOf(plugboard[c] ?: c)

        // 3. Rotors forward (Right to Left)
        index = rightRotor.forward(index)
        index = middleRotor.forward(index)
        index = leftRotor.forward(index)

        // 4. Reflector
        val reflectedChar = reflector[index]
        index = alphabet.indexOf(reflectedChar)

        // 5. Rotors backward (Left to Right)
        index = leftRotor.backward(index)
        index = middleRotor.backward(index)
        index = rightRotor.backward(index)

        // 6. Plugboard backward
        val outputChar = alphabet[index]
        return plugboard.entries.find { it.value == outputChar }?.key ?: outputChar
    }

    /**
     * Process a full string.
     */
    fun process(input: String): String {
        return input.uppercase().map { processChar(it) }.joinToString("")
    }
}

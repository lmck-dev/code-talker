package com.codetalker.logic.enigma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class EnigmaMachineTest {
    private val rotor1 = Rotor("I", "EKMFLGDQVZNTOWYHXUSPAIBRCJ", 'Q')
    private val rotor2 = Rotor("II", "AJDKSIRUXBLHWTMCQGZNPYFVOE", 'E')
    private val rotor3 = Rotor("III", "BDFHJLCPRTXVZNYEIWGAKMUSQO", 'V')
    
    private val enigma = EnigmaMachine(rotor1, rotor2, rotor3)

    @Test
    fun testEncryption() {
        val input = "HELLO"
        val encrypted = enigma.process(input)
        assertNotEquals(input, encrypted)
    }

    @Test
    fun testSymmetry() {
        val input = "ENIGMA"
        
        // Reset rotors for decryption
        val r1 = Rotor("I", "EKMFLGDQVZNTOWYHXUSPAIBRCJ", 'Q')
        val r2 = Rotor("II", "AJDKSIRUXBLHWTMCQGZNPYFVOE", 'E')
        val r3 = Rotor("III", "BDFHJLCPRTXVZNYEIWGAKMUSQO", 'V')
        val machine1 = EnigmaMachine(r1, r2, r3)
        val encrypted = machine1.process(input)

        val r4 = Rotor("I", "EKMFLGDQVZNTOWYHXUSPAIBRCJ", 'Q')
        val r5 = Rotor("II", "AJDKSIRUXBLHWTMCQGZNPYFVOE", 'E')
        val r6 = Rotor("III", "BDFHJLCPRTXVZNYEIWGAKMUSQO", 'V')
        val machine2 = EnigmaMachine(r4, r5, r6)
        val decrypted = machine2.process(encrypted)

        assertEquals(input, decrypted)
    }
}

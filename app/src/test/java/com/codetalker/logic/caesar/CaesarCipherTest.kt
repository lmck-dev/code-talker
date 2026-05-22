package com.codetalker.logic.caesar

import org.junit.Assert.assertEquals
import org.junit.Test

class CaesarCipherTest {
    private val cipher = CaesarCipher()

    @Test
    fun testEncode() {
        assertEquals("DEF", cipher.encode("ABC", 3))
        assertEquals("XYZ", cipher.encode("ABC", 23))
    }

    @Test
    fun testDecode() {
        assertEquals("ABC", cipher.decode("DEF", 3))
        assertEquals("ABC", cipher.decode("XYZ", 23))
    }

    @Test
    fun testSymmetry() {
        val input = "Hello World"
        assertEquals(input, cipher.decode(cipher.encode(input, 13), 13))
    }

    @Test
    fun testNonAlphaPassthrough() {
        assertEquals("A1B!", cipher.encode("A1B!", 0))
        assertEquals("D3E!", cipher.encode("A3B!", 3))
    }

    @Test
    fun testWrapAround() {
        assertEquals("ABC", cipher.encode("XYZ", 3))
    }

    @Test
    fun testNegativeShiftNormalized() {
        assertEquals("ABC", cipher.decode("DEF", 3))
        assertEquals("ABC", cipher.encode("DEF", -3))
    }
}

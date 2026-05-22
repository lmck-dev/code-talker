package com.codetalker.logic.replacement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplacementCipherTest {
    private val cipher = ReplacementCipher()
    private val reversed = "ZYXWVUTSRQPONMLKJIHGFEDCBA"

    @Test
    fun testEncode() {
        assertEquals("ZYX", cipher.encode("ABC", reversed))
        assertEquals("zyxwvutsrqponmlkjihgfedcba", cipher.encode("abcdefghijklmnopqrstuvwxyz", reversed))
    }

    @Test
    fun testDecode() {
        assertEquals("ABC", cipher.decode("ZYX", reversed))
    }

    @Test
    fun testSymmetry() {
        val input = "Hello World"
        assertEquals(input, cipher.decode(cipher.encode(input, reversed), reversed))
    }

    @Test
    fun testNonAlphaPassthrough() {
        assertEquals("Z Y X!", cipher.encode("A B C!", reversed))
    }

    @Test
    fun testValidation() {
        assertTrue(cipher.isValid(reversed))
        assertFalse(cipher.isValid("AAAA"))
        assertFalse(cipher.isValid("SHORT"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidAlphabetThrows() {
        cipher.encode("ABC", "NOTVALID")
    }
}

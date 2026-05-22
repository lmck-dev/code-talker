package com.codetalker.logic.morse

import org.junit.Assert.assertEquals
import org.junit.Test

class MorseCodecTest {
    private val codec = MorseCodec()

    @Test
    fun testEncode() {
        assertEquals(".... . .-.. .-.. --- / .-- --- .-. .-.. -..", codec.encode("HELLO WORLD"))
        assertEquals(".--- .- ...- .-", codec.encode("JAVA"))
    }

    @Test
    fun testDecode() {
        assertEquals("HELLO WORLD", codec.decode(".... . .-.. .-.. --- / .-- --- .-. .-.. -.."))
        assertEquals("JAVA", codec.decode(".--- .- ...- .-"))
    }

    @Test
    fun testSymmetry() {
        val input = "QUICK BROWN FOX"
        val encoded = codec.encode(input)
        assertEquals(input, codec.decode(encoded))
    }
}

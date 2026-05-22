package com.codetalker.logic.character

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class BrailleCodecTest {
    private val codec = BrailleCodec()

    @Test fun testEncode() {
        assertEquals("⠓⠑⠇⠇⠕", codec.encode("HELLO"))
        assertEquals("⠓⠑⠇⠇⠕", codec.encode("hello"))
    }

    @Test fun testDecode() {
        assertEquals("HELLO", codec.decode("⠓⠑⠇⠇⠕"))
    }

    @Test fun testSymmetry() {
        val input = "QUICK BROWN FOX"
        assertEquals(input, codec.decode(codec.encode(input)))
    }

    @Test fun testSpacePreserved() {
        val encoded = codec.encode("A B")
        assertNotEquals("⠁⠃", encoded)
        assertEquals("A B", codec.decode(encoded))
    }
}

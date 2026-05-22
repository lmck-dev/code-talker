package com.codetalker.logic.character

import org.junit.Assert.assertEquals
import org.junit.Test

class NatoCodecTest {
    private val codec = NatoCodec()

    @Test fun testEncode() {
        assertEquals("Sierra Oscar Sierra", codec.encode("SOS"))
        assertEquals("Alpha Lima Papa Hotel Alpha", codec.encode("ALPHA"))
    }

    @Test fun testDecode() {
        assertEquals("SOS", codec.decode("Sierra Oscar Sierra"))
    }

    @Test fun testSymmetry() {
        val input = "HELLO"
        assertEquals(input, codec.decode(codec.encode(input)))
    }

    @Test fun testCaseInsensitiveDecode() {
        assertEquals("A", codec.decode("alpha"))
        assertEquals("A", codec.decode("ALPHA"))
    }
}

package com.codetalker.logic.language

import org.junit.Assert.assertEquals
import org.junit.Test

class TokenizerTest {

    @Test fun testTokenizeWords() {
        assertEquals(listOf("hello", "world"), Tokenizer.tokenizeWords("hello world"))
        assertEquals(listOf("one"), Tokenizer.tokenizeWords("  one  "))
        assertEquals(emptyList<String>(), Tokenizer.tokenizeWords("   "))
    }

    @Test fun testTokenizeChars() {
        assertEquals(listOf("A", "B", "C"), Tokenizer.tokenizeChars("ABC"))
    }

    @Test fun testJoinWords() {
        assertEquals("hello world", Tokenizer.joinWords(listOf("hello", "world")))
    }
}

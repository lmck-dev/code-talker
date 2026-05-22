package com.codetalker.logic.caesar

class CaesarCipher {
    fun encode(input: String, shift: Int): String = shift(input, shift)
    fun decode(input: String, shift: Int): String = shift(input, -shift)

    private fun shift(input: String, shift: Int): String {
        val s = ((shift % 26) + 26) % 26
        return input.map { c ->
            when {
                c.isUpperCase() -> 'A' + (c - 'A' + s) % 26
                c.isLowerCase() -> 'a' + (c - 'a' + s) % 26
                else -> c
            }
        }.joinToString("")
    }
}

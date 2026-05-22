package com.codetalker.logic.replacement

class ReplacementCipher {
    fun encode(input: String, alphabet: String): String {
        validate(alphabet)
        return input.map { c ->
            when {
                c.isUpperCase() -> alphabet[c - 'A'].uppercaseChar()
                c.isLowerCase() -> alphabet[c - 'a'].lowercaseChar()
                else -> c
            }
        }.joinToString("")
    }

    fun decode(input: String, alphabet: String): String {
        validate(alphabet)
        val upper = alphabet.uppercase()
        return input.map { c ->
            when {
                c.isUpperCase() -> {
                    val idx = upper.indexOf(c)
                    if (idx >= 0) 'A' + idx else c
                }
                c.isLowerCase() -> {
                    val idx = upper.indexOf(c.uppercaseChar())
                    if (idx >= 0) 'a' + idx else c
                }
                else -> c
            }
        }.joinToString("")
    }

    fun isValid(alphabet: String): Boolean =
        alphabet.length == 26 && alphabet.uppercase().toSet().size == 26

    private fun validate(alphabet: String) {
        require(isValid(alphabet)) { "Alphabet must be exactly 26 unique letters" }
    }
}

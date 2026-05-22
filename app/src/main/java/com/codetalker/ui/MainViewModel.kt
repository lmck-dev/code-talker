package com.codetalker.ui

import androidx.lifecycle.ViewModel
import com.codetalker.logic.caesar.CaesarCipher
import com.codetalker.logic.enigma.EnigmaMachine
import com.codetalker.logic.enigma.Rotor
import com.codetalker.logic.morse.MorseCodec
import com.codetalker.logic.replacement.ReplacementCipher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

enum class CipherTab { MORSE, ENIGMA, CAESAR, REPLACEMENT }

data class EnigmaSettings(
    val rotorPositions: Triple<Int, Int, Int> = Triple(0, 0, 0),
    val ringSettings: Triple<Int, Int, Int> = Triple(0, 0, 0),
    val plugboard: String = ""
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val morseCodec: MorseCodec,
    private val caesarCipher: CaesarCipher,
    private val replacementCipher: ReplacementCipher
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(CipherTab.MORSE)
    val selectedTab: StateFlow<CipherTab> = _selectedTab

    private val _topText = MutableStateFlow("")
    val topText: StateFlow<String> = _topText

    private val _bottomText = MutableStateFlow("")
    val bottomText: StateFlow<String> = _bottomText

    private val _isSwapped = MutableStateFlow(false)
    val isSwapped: StateFlow<Boolean> = _isSwapped

    private val _caesarShift = MutableStateFlow(3)
    val caesarShift: StateFlow<Int> = _caesarShift

    private val _replacementAlphabet = MutableStateFlow("ZYXWVUTSRQPONMLKJIHGFEDCBA")
    val replacementAlphabet: StateFlow<String> = _replacementAlphabet

    private val _enigmaSettings = MutableStateFlow(EnigmaSettings())
    val enigmaSettings: StateFlow<EnigmaSettings> = _enigmaSettings

    fun onTabSelected(tab: CipherTab) {
        _selectedTab.value = tab
        _topText.value = ""
        _bottomText.value = ""
        _isSwapped.value = false
    }

    fun onTopTextChanged(text: String) {
        _topText.value = text
        recompute()
    }

    fun onSwap() {
        val prev = _topText.value
        _topText.value = _bottomText.value
        _isSwapped.value = !_isSwapped.value
        _bottomText.value = prev
        recompute()
    }

    fun onCaesarShiftChanged(shift: Int) {
        _caesarShift.value = shift
        recompute()
    }

    fun onReplacementAlphabetChanged(alphabet: String) {
        _replacementAlphabet.value = alphabet
        recompute()
    }

    fun onEnigmaSettingsChanged(settings: EnigmaSettings) {
        _enigmaSettings.value = settings
        recompute()
    }

    private fun recompute() {
        val input = _topText.value
        if (input.isEmpty()) {
            _bottomText.value = ""
            return
        }
        val swapped = _isSwapped.value
        _bottomText.value = try {
            when (_selectedTab.value) {
                CipherTab.MORSE -> if (!swapped) morseCodec.encode(input) else morseCodec.decode(input)
                CipherTab.ENIGMA -> processEnigma(input)
                CipherTab.CAESAR -> {
                    val shift = _caesarShift.value
                    if (!swapped) caesarCipher.encode(input, shift) else caesarCipher.decode(input, shift)
                }
                CipherTab.REPLACEMENT -> {
                    val alpha = _replacementAlphabet.value
                    if (replacementCipher.isValid(alpha)) {
                        if (!swapped) replacementCipher.encode(input, alpha) else replacementCipher.decode(input, alpha)
                    } else ""
                }
            }
        } catch (e: Exception) {
            ""
        }
    }

    private fun processEnigma(input: String): String {
        val s = _enigmaSettings.value
        val (p1, p2, p3) = s.rotorPositions
        val (r1, r2, r3) = s.ringSettings
        val plugboard = parsePlugboard(s.plugboard)
        val machine = EnigmaMachine(
            leftRotor = Rotor("I", "EKMFLGDQVZNTOWYHXUSPAIBRCJ", 'Q', p1, r1),
            middleRotor = Rotor("II", "AJDKSIRUXBLHWTMCQGZNPYFVOE", 'E', p2, r2),
            rightRotor = Rotor("III", "BDFHJLCPRTXVZNYEIWGAKMUSQO", 'V', p3, r3),
            plugboard = plugboard
        )
        return machine.process(input)
    }

    private fun parsePlugboard(input: String): Map<Char, Char> {
        if (input.isBlank()) return emptyMap()
        return input.split(",")
            .mapNotNull { pair ->
                val p = pair.trim().uppercase()
                if (p.length == 2 && p[0].isLetter() && p[1].isLetter() && p[0] != p[1])
                    p[0] to p[1]
                else null
            }
            .flatMap { (a, b) -> listOf(a to b, b to a) }
            .toMap()
    }
}

package com.codetalker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codetalker.logic.language.Language
import com.codetalker.logic.language.LanguageRegistry
import com.codetalker.logic.language.TranslationEngine
import com.codetalker.logic.language.TranslationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TranslationStatus { IDLE, LOADING, OFFLINE, API, ERROR }

@HiltViewModel
class MainViewModel @Inject constructor(
    val registry: LanguageRegistry,
    private val engine: TranslationEngine
) : ViewModel() {

    private val _sourceLang = MutableStateFlow<Language>(Language.PlainText)
    val sourceLang: StateFlow<Language> = _sourceLang

    private val _targetLang = MutableStateFlow<Language>(registry.languages.getOrElse(1) { Language.PlainText })
    val targetLang: StateFlow<Language> = _targetLang

    private val _topText = MutableStateFlow("")
    val topText: StateFlow<String> = _topText

    private val _bottomText = MutableStateFlow("")
    val bottomText: StateFlow<String> = _bottomText

    private val _isSwapped = MutableStateFlow(false)
    val isSwapped: StateFlow<Boolean> = _isSwapped

    private val _status = MutableStateFlow(TranslationStatus.IDLE)
    val status: StateFlow<TranslationStatus> = _status

    private var computeJob: Job? = null

    fun onSourceLangChanged(lang: Language) {
        _sourceLang.value = lang
        recompute()
    }

    fun onTargetLangChanged(lang: Language) {
        _targetLang.value = lang
        recompute()
    }

    fun onTopTextChanged(text: String) {
        _topText.value = text
        recompute()
    }

    fun onSwap() {
        val prevTop = _topText.value
        _topText.value = _bottomText.value
        _bottomText.value = prevTop
        _isSwapped.value = !_isSwapped.value
        recompute()
    }

    private fun recompute() {
        computeJob?.cancel()
        val input = _topText.value
        if (input.isBlank()) {
            _bottomText.value = ""
            _status.value = TranslationStatus.IDLE
            return
        }
        computeJob = viewModelScope.launch {
            delay(150) // debounce rapid typing
            _status.value = TranslationStatus.LOADING
            try {
                val result: TranslationResult = engine.translate(
                    input = input,
                    source = _sourceLang.value,
                    target = _targetLang.value,
                    isReverse = _isSwapped.value
                )
                _bottomText.value = result.output
                _status.value = when {
                    result.usedApi   -> TranslationStatus.API
                    else             -> TranslationStatus.OFFLINE
                }
            } catch (e: Exception) {
                _status.value = TranslationStatus.ERROR
            }
        }
    }
}

package com.alerpo.foodcatalog.ui.screens.yesno

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alerpo.foodcatalog.domain.usecase.GetYesNoAnswerUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Состояние экрана «Да или Нет?».
 *
 * @param question текст вопроса в поле ввода
 * @param answer ответ API уже на русском: "Да" / "Нет" / "Может быть" или null
 * @param imageUrl ссылка на GIF (приходит вместе с answer)
 * @param isLoading идёт запрос к yesno.wtf
 * @param error текст ошибки сети или null
 */
data class YesNoUiState(
    val question: String = "",
    val answer: String? = null,
    val imageUrl: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    /** Кнопка «Спросить» активна, если вопрос введён и нет текущей загрузки. */
    val canAsk: Boolean
        get() = question.isNotBlank() && !isLoading
}

/**
 * ViewModel экрана «Да или Нет?».
 *
 * Вопрос в API не передаётся (yesno.wtf игнорирует контекст и всегда
 * возвращает случайный ответ), поле ввода нужно только для UX.
 *
 * Ответ API ("yes" / "no" / "maybe") переводим на русский прямо здесь,
 * чтобы UI получал готовый текст и не занимался маппингом.
 */
class YesNoViewModel(
    private val getYesNoAnswerUseCase: GetYesNoAnswerUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(YesNoUiState())
    val uiState: StateFlow<YesNoUiState> = _uiState.asStateFlow()

    /** Обновить текст вопроса (без запроса). */
    fun onQuestionChange(question: String) {
        _uiState.update { it.copy(question = question) }
    }

    /** Нажатие «Спросить» / «Повторить». */
    fun onAsk() {
        if (!_uiState.value.canAsk) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    answer = null,
                    imageUrl = null
                )
            }

            try {
                val response = getYesNoAnswerUseCase()
                if (response == null) {
                    _uiState.update {
                        it.copy(isLoading = false, error = ERROR_MESSAGE)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            answer = translateAnswer(response.answer),
                            imageUrl = response.image,
                            error = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = ERROR_MESSAGE)
                }
            }
        }
    }

    /** "yes" → "Да", "no" → "Нет", "maybe" → "Может быть". */
    private fun translateAnswer(raw: String): String = when (raw.trim().lowercase()) {
        "yes" -> "Да"
        "no" -> "Нет"
        "maybe" -> "Может быть"
        else -> raw.replaceFirstChar { it.uppercaseChar() }
    }

    companion object {
        const val ERROR_MESSAGE = "Не удалось загрузить данные"
    }
}
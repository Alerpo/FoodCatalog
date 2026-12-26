package com.alerpo.foodcatalog.ui.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.domain.usecase.GetFavoritesUseCase
import com.alerpo.foodcatalog.domain.usecase.GetProductDetailsUseCase
import com.alerpo.foodcatalog.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Состояние экрана деталей продукта.
 *
 * @param product загруженный продукт или null (пока грузится / ошибка / не найден)
 * @param isLoading первичная загрузка (спиннер по центру)
 * @param error текст ошибки или null
 * @param isNotFound сервер ответил 404 — продукт отсутствует в базе OFF
 * @param isFavorite продукт сейчас в избранном (для кнопки-сердечка)
 */
data class DetailsUiState(
    val product: Product? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val isNotFound: Boolean = false,
    val isFavorite: Boolean = false
)

/**
 * ViewModel экрана деталей продукта.
 *
 * Логика:
 * - при старте грузим детали по штрихкоду через GetProductDetailsUseCase;
 * - если продукт не найден (404) → isNotFound = true («Продукт не найден»);
 * - если сеть упала → фолбэк: пытаемся взять продукт из избранного
 *   (там хранится минимум полей — офлайн-просмотр из сценария 4 ТЗ);
 *   если и в избранном нет → ErrorContent с «Повторить»;
 * - isFavorite подписан на Flow из Room — сердечко обновляется само
 *   после ToggleFavoriteUseCase, ручной пересчёт не нужен.
 */
class DetailsViewModel(
    private val code: String,
    private val getProductDetailsUseCase: GetProductDetailsUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    init {
        observeFavoriteStatus()
        loadDetails()
    }

    /**
     * Реактивно следим за избранным: как только продукт добавлен/удалён
     * (в том числе через ToggleFavoriteUseCase), сердечко обновится.
     */
    private fun observeFavoriteStatus() {
        viewModelScope.launch {
            getFavoritesUseCase().collect { favorites ->
                val isFav = favorites.any { it.code == code }
                _uiState.update { it.copy(isFavorite = isFav) }
            }
        }
    }

    /** Первичная загрузка деталей (и повтор по кнопке «Повторить»). */
    fun loadDetails() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    isNotFound = false
                )
            }
            try {
                val product = getProductDetailsUseCase(code)
                if (product == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isNotFound = true,
                            error = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            product = product,
                            isLoading = false,
                            error = null,
                            isNotFound = false
                        )
                    }
                }
            } catch (e: Exception) {
                // Фолбэк: если продукт есть в избранном — показываем кэш
                // (офлайн-просмотр из сценария 4 ТЗ). Нутриенты, кроме калорий,
                // в Entity не хранятся — в UI на их месте будет «—».
                val cached = runCatching {
                    getFavoritesUseCase().first().find { it.code == code }
                }.getOrNull()

                if (cached != null) {
                    _uiState.update {
                        it.copy(
                            product = cached,
                            isLoading = false,
                            error = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = ERROR_MESSAGE
                        )
                    }
                }
            }
        }
    }

    /** Кнопка «Повторить» на экране ошибки. */
    fun onRetry() = loadDetails()

    /**
     * Нажатие на сердечко.
     *
     * ToggleFavoriteUseCase(product, isFavorite): при isFavorite = true
     * удаляет из БД, при false — добавляет. Состояние сердечка обновится
     * само через observeFavoriteStatus() (Flow из Room переиздастся).
     */
    fun onToggleFavorite() {
        val product = _uiState.value.product ?: return
        val currentlyFavorite = _uiState.value.isFavorite

        viewModelScope.launch {
            runCatching {
                toggleFavoriteUseCase(product, currentlyFavorite)
            }
            // Ошибку записи в БД намеренно проглатываем: UI не должен падать
            // из-за редкого сбоя локальной базы.
        }
    }

    companion object {
        const val ERROR_MESSAGE = "Не удалось загрузить данные"
    }
}
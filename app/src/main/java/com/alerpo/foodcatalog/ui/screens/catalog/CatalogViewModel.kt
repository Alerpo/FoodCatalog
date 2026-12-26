package com.alerpo.foodcatalog.ui.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.domain.usecase.GetPopularProductsUseCase
import com.alerpo.foodcatalog.domain.usecase.GetProductsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Состояние экрана каталога.
 *
 * @param products текущий список (популярные или результат поиска)
 * @param query текст в поле поиска (контролируемое состояние)
 * @param isLoading первичная загрузка (показываем CircularProgressIndicator)
 * @param isRefreshing pull-to-refresh (спиннер поверх списка)
 * @param error текст ошибки или null
 */
data class CatalogUiState(
    val products: List<Product> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel экрана каталога.
 *
 * Логика:
 * - при старте грузим популярные продукты (getPopularProductsUseCase);
 * - по кнопке «Найти» — поиск по введённому запросу (getProductsUseCase);
 * - пустой запрос в «Найти» возвращает популярные;
 * - pull-to-refresh повторяет последнюю операцию (поиск или популярные);
 * - при ошибке сети — состояние error с кнопкой «Повторить».
 *
 * Запросы не выполняются по мере ввода текста: у Open Food Facts
 * лимит 10 запросов/мин на поиск (см. ТЗ, сценарий 2), поэтому
 * поиск инициируется только явной кнопкой.
 */
class CatalogViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val getPopularProductsUseCase: GetPopularProductsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    /** null = сейчас показываем популярные; иначе — последний поисковый запрос. */
    private var lastQuery: String? = null

    init {
        loadPopular()
    }

    /** Обновить текст в поле поиска (без запроса). */
    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    /** Нажатие «Найти». */
    fun onSearch() {
        val query = _uiState.value.query.trim()
        if (query.isEmpty()) {
            loadPopular()
        } else {
            lastQuery = query
            runLoad { getProductsUseCase(query) }
        }
    }

    /** Свайп вниз (pull-to-refresh) — повторяем последнюю операцию. */
    fun onRefresh() {
        val query = lastQuery
        if (query == null) {
            loadPopular(refresh = true)
        } else {
            runLoad(refresh = true) { getProductsUseCase(query) }
        }
    }

    /** Кнопка «Повторить» на экране ошибки. */
    fun onRetry() {
        val query = lastQuery
        if (query == null) {
            loadPopular()
        } else {
            runLoad { getProductsUseCase(query) }
        }
    }

    private fun loadPopular(refresh: Boolean = false) {
        lastQuery = null
        runLoad(refresh) { getPopularProductsUseCase() }
    }

    private fun runLoad(
        refresh: Boolean = false,
        block: suspend () -> List<Product>
    ) {
        viewModelScope.launch {
            if (refresh) {
                _uiState.update { it.copy(isRefreshing = true, error = null) }
            } else {
                // Очищаем старый список: пока идёт новый поиск/загрузка —
                // показываем спиннер; при ошибке products останется пустым
                // и сработает ветка ErrorContent.
                _uiState.update {
                    it.copy(
                        isLoading = true,
                        error = null,
                        products = emptyList()
                    )
                }
            }

            try {
                val products = block()
                _uiState.update {
                    it.copy(
                        products = products,
                        isLoading = false,
                        isRefreshing = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = ERROR_MESSAGE
                    )
                }
            }
        }
    }

    companion object {
        const val ERROR_MESSAGE = "Не удалось загрузить данные"
    }
}
package com.alerpo.foodcatalog.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.domain.usecase.GetFavoritesUseCase
import com.alerpo.foodcatalog.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Состояние экрана избранного.
 *
 * @param products список избранных продуктов (из Room, реактивно)
 * @param isLoading true до первой эмиссии Flow
 */
data class FavoritesUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = true
)

/**
 * ViewModel экрана избранного.
 *
 * Подписан на Flow<List<Product>> из Room (GetFavoritesUseCase).
 * Room сам переиздаёт Flow при insert/delete — список обновляется
 * реактивно, без ручного refresh.
 *
 * Удаление: ToggleFavoriteUseCase(product, isFavorite = true) —
 * по контракту UseCase-а true означает «сейчас в избранном» → удалить.
 */
class FavoritesViewModel(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getFavoritesUseCase().collect { favorites ->
                _uiState.update {
                    it.copy(products = favorites, isLoading = false)
                }
            }
        }
    }

    /** Удалить продукт из избранного (свайп или кнопка удаления). */
    fun onRemove(product: Product) {
        viewModelScope.launch {
            runCatching {
                toggleFavoriteUseCase(product, isFavorite = true)
            }
            // Ошибку записи в БД проглатываем — UI не должен падать.
            // Список обновится сам, когда Room переиздаст Flow.
        }
    }
}
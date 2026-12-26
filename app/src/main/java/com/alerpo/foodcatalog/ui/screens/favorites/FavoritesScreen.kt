package com.alerpo.foodcatalog.ui.screens.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alerpo.foodcatalog.FoodCatalogApplication
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.ui.components.ProductCard

/**
 * Экран избранного.
 *
 * - LazyColumn, наблюдающий за Flow из Room (реактивно);
 * - карточка = ProductCard, свайпается только она (weight 1f);
 * - кнопка удаления (корзина) — справа от карточки, вне SwipeToDismissBox;
 * - Swipe-to-dismiss (справа налево) по карточке показывает красную подложку
 *   с текстом «Удалить» (без второй иконки корзины);
 * - пустое состояние: «Вы пока не добавили ни одного продукта в избранное».
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onProductClick: (String) -> Unit
) {
    val viewModel = rememberFavoritesViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Избранное") }) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            val products = state.products

            when {
                state.isLoading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                products.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Вы пока не добавили ни одного продукта в избранное",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = products,
                            key = { it.code }
                        ) { product ->
                            SwipeToDeleteItem(
                                product = product,
                                onClick = { onProductClick(product.code) },
                                onDelete = { viewModel.onRemove(product) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Одна строка избранного:
 * [ SwipeToDismissBox(ProductCard) ] [ IconButton(Delete) ]
 *
 * Свайпается только карточка (weight 1f), кнопка удаления стоит справа
 * и не участвует в свайпе. В фоне свайпа — красная подложка с текстом
 * «Удалить», без иконки, чтобы на экране не было двух корзин.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteItem(
    product: Product,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SwipeToDismissBox(
            state = dismissState,
            enableDismissFromStartToEnd = false,
            enableDismissFromEndToStart = true,
            modifier = Modifier.weight(1f),
            backgroundContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = "Удалить",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        ) {
            ProductCard(
                product = product,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            )
        }

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Удалить из избранного",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun rememberFavoritesViewModel(): FavoritesViewModel {
    val app = LocalContext.current.applicationContext as FoodCatalogApplication
    return viewModel(
        key = "favorites",
        factory = viewModelFactory {
            initializer {
                FavoritesViewModel(
                    getFavoritesUseCase = app.dependencies.getFavoritesUseCase,
                    toggleFavoriteUseCase = app.dependencies.toggleFavoriteUseCase
                )
            }
        }
    )
}
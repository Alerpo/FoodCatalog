package com.alerpo.foodcatalog.ui.screens.catalog

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.alerpo.foodcatalog.FoodCatalogApplication
import com.alerpo.foodcatalog.ui.components.ErrorContent
import com.alerpo.foodcatalog.ui.components.ProductCard

/**
 * Экран каталога продуктов.
 *
 * Структура:
 * - TopAppBar с заголовком;
 * - Row: поле поиска + кнопка «Найти» (поиск только по кнопке,
 *   т.к. у OFF лимит 10 запросов/мин);
 * - содержимое в PullToRefreshBox:
 *   - первичная загрузка → CircularProgressIndicator;
 *   - ошибка без данных → ErrorContent с «Повторить»;
 *   - пусто → «Ничего не найдено»;
 *   - портрет → LazyColumn;
 *   - ландшафт → LazyVerticalGrid(2 колонки).
 *
 * ViewModel создаётся через viewModelFactory из ручного DI-контейнера
 * (FoodCatalogApplication.dependencies), Hilt не используется.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    onProductClick: (String) -> Unit
) {
    val viewModel = rememberCatalogViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Каталог продуктов") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Поиск продукта") },
                    singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = viewModel::onSearch) {
                    Text("Найти")
                }
            }

            val isLandscape =
                LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::onRefresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val error = state.error
                val products = state.products

                when {
                    state.isLoading && products.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    error != null && products.isEmpty() -> {
                        ErrorContent(
                            message = error,
                            onRetry = viewModel::onRetry
                        )
                    }

                    products.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Ничего не найдено",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    isLandscape -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            gridItems(
                                items = products,
                                key = { it.code }
                            ) { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onProductClick(product.code) }
                                )
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            listItems(
                                items = products,
                                key = { it.code }
                            ) { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onProductClick(product.code) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Получить CatalogViewModel из ручного DI-контейнера.
 *
 * viewModelFactory { initializer { ... } } — стандартный способ без Hilt:
 * фабрика вызывается один раз, ViewModel переживает рекомпозицию и поворот
 * экрана (хранится в ViewModelStore владельца — NavBackStackEntry).
 */
@Composable
private fun rememberCatalogViewModel(): CatalogViewModel {
    val app = LocalContext.current.applicationContext as FoodCatalogApplication
    return viewModel(
        key = "catalog",
        factory = viewModelFactory {
            initializer {
                CatalogViewModel(
                    getProductsUseCase = app.dependencies.getProductsUseCase,
                    getPopularProductsUseCase = app.dependencies.getPopularProductsUseCase
                )
            }
        }
    )
}
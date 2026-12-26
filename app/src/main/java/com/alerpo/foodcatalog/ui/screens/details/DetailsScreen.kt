package com.alerpo.foodcatalog.ui.screens.details

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.alerpo.foodcatalog.FoodCatalogApplication
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.ui.components.ErrorContent
import com.alerpo.foodcatalog.ui.components.NutriScoreBadge
import java.util.Locale

/**
 * Экран деталей продукта.
 *
 * Структура:
 * - TopAppBar: кнопка «Назад» + название + кнопка-сердечко;
 * - содержимое:
 *   - первичная загрузка → CircularProgressIndicator по центру;
 *   - ошибка без кэша → ErrorContent с «Повторить»;
 *   - 404 → «Продукт не найден»;
 *   - портрет → фото сверху, описание снизу (одна колонка в scroll);
 *   - ландшафт → фото слева, описание справа (две колонки).
 *
 * Сердечко меняет состояние реактивно (Flow из Room в DetailsViewModel):
 * после ToggleFavoriteUseCase isFavorite пересчитывается автоматически.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    code: String,
    onBack: () -> Unit
) {
    val viewModel = rememberDetailsViewModel(code)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val isLandscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.product?.productName?.takeIf { it.isNotBlank() }
                            ?: "Детали продукта",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                actions = {
                    if (state.product != null) {
                        IconButton(onClick = viewModel::onToggleFavorite) {
                            Icon(
                                imageVector = if (state.isFavorite) {
                                    Icons.Filled.Favorite
                                } else {
                                    Icons.Filled.FavoriteBorder
                                },
                                contentDescription = if (state.isFavorite) {
                                    "Удалить из избранного"
                                } else {
                                    "В избранное"
                                },
                                tint = if (state.isFavorite) {
                                    Color(0xFFE53935)
                                } else {
                                    LocalContentColor.current
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            val product = state.product
            val error = state.error

            when {
                // Первичная загрузка: продукта ещё нет — спиннер по центру.
                // Если product уже есть (фолбэк на кэш), спиннер не показываем,
                // чтобы не мигать при «Повторить».
                state.isLoading && product == null -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                error != null -> {
                    ErrorContent(
                        message = error,
                        onRetry = viewModel::onRetry,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.isNotFound -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Продукт не найден",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                product != null -> {
                    if (isLandscape) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            ProductImage(
                                product = product,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                DetailsContent(product = product)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            ProductImage(
                                product = product,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(16.dp))
                            DetailsContent(product = product)
                        }
                    }
                }
            }
        }
    }
}

/** Большое фото упаковки в скруглённой подложке. */
@Composable
private fun ProductImage(
    product: Product,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.height(240.dp)
    ) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.productName,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/** Название, бренд, Nutri-Score, ингредиенты и таблица пищевой ценности. */
@Composable
private fun DetailsContent(product: Product) {
    Text(
        text = product.productName?.takeIf { it.isNotBlank() } ?: "Без названия",
        style = MaterialTheme.typography.headlineSmall
    )

    if (!product.brands.isNullOrBlank()) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = product.brands,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Spacer(Modifier.height(8.dp))
    NutriScoreBadge(grade = product.nutriscoreGrade)

    Spacer(Modifier.height(16.dp))
    Text(
        text = "Ингредиенты",
        style = MaterialTheme.typography.titleMedium
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = product.ingredientsText?.takeIf { it.isNotBlank() } ?: "Нет данных",
        style = MaterialTheme.typography.bodyMedium
    )

    Spacer(Modifier.height(16.dp))
    Text(
        text = "Пищевая ценность на 100 г",
        style = MaterialTheme.typography.titleMedium
    )
    Spacer(Modifier.height(8.dp))
    NutritionRow("Калории", product.calories, "ккал")
    NutritionRow("Белки", product.proteins, "г")
    NutritionRow("Жиры", product.fat, "г")
    NutritionRow("Углеводы", product.carbohydrates, "г")
    NutritionRow("Сахар", product.sugars, "г")
    NutritionRow("Соль", product.salt, "г")
}

/** Строка таблицы: название слева, значение+единица справа. null → «—». */
@Composable
private fun NutritionRow(
    label: String,
    value: Double?,
    unit: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value?.let {
                String.format(Locale.US, "%.1f", it) + " " + unit
            } ?: "—",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Получить DetailsViewModel из ручного DI-контейнера.
 *
 * key = "details_$code" — если (теоретически) два разных продукта откроются
 * одновременно в одном ViewModelStore, у них будут разные ViewModel.
 */
@Composable
private fun rememberDetailsViewModel(code: String): DetailsViewModel {
    val app = LocalContext.current.applicationContext as FoodCatalogApplication
    return viewModel(
        key = "details_$code",
        factory = viewModelFactory {
            initializer {
                DetailsViewModel(
                    code = code,
                    getProductDetailsUseCase = app.dependencies.getProductDetailsUseCase,
                    getFavoritesUseCase = app.dependencies.getFavoritesUseCase,
                    toggleFavoriteUseCase = app.dependencies.toggleFavoriteUseCase
                )
            }
        }
    )
}
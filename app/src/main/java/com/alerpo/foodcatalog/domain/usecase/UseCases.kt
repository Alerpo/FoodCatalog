package com.alerpo.foodcatalog.domain.usecase

import com.alerpo.foodcatalog.data.api.YesNoApi
import com.alerpo.foodcatalog.data.api.dto.YesNoResponse
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

/**
 * Получить список продуктов по поисковому запросу.
 *
 * Заглушка — полная реализация в коммите №15.
 */
class GetProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(query: String): List<Product> {
        return repository.searchProducts(query)
    }
}

/**
 * Получить популярные продукты для начальной загрузки каталога.
 *
 * Заглушка — полная реализация в коммите №15.
 */
class GetPopularProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(): List<Product> {
        return repository.getPopularProducts()
    }
}

/**
 * Получить детали продукта по штрихкоду.
 *
 * Заглушка — полная реализация в коммите №16.
 */
class GetProductDetailsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(code: String): Product? {
        return repository.getProductDetails(code)
    }
}

/**
 * Получить все избранные продукты как реактивный поток.
 *
 * Заглушка — полная реализация в коммите №17.
 */
class GetFavoritesUseCase(private val repository: ProductRepository) {
    operator fun invoke(): Flow<List<Product>> {
        return repository.getFavoriteProducts()
    }
}

/**
 * Переключить статус "в избранном" (добавить/удалить).
 *
 * Заглушка — полная реализация в коммите №17.
 */
class ToggleFavoriteUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(product: Product, isFavorite: Boolean) {
        if (isFavorite) {
            repository.removeFromFavorites(product.code)
        } else {
            repository.addToFavorites(product)
        }
    }
}

/**
 * Получить случайный ответ "да/нет/может быть" с GIF.
 *
 * Заглушка — полная реализация в коммите №18.
 */
class GetYesNoAnswerUseCase(private val api: YesNoApi) {
    suspend operator fun invoke(): YesNoResponse? {
        return api.getAnswer()
    }
}
package com.alerpo.foodcatalog.domain.usecase

import com.alerpo.foodcatalog.data.api.YesNoApi
import com.alerpo.foodcatalog.data.api.dto.YesNoResponse
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.domain.repository.ProductRepository

/**
 * Получить список продуктов по поисковому запросу.
 * Заглушка — реальная реализация в коммите №15.
 */
class GetProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(query: String): List<Product> {
        return emptyList()
    }
}

/**
 * Получить детали продукта по штрихкоду.
 * Заглушка — реальная реализация в коммите №16.
 */
class GetProductDetailsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(code: String): Product? {
        return null
    }
}

/**
 * Переключить статус "в избранном" (добавить/удалить).
 * Заглушка — реальная реализация в коммите №17.
 */
class ToggleFavoriteUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(product: Product, isFavorite: Boolean) {
        // пока ничего не делаем
    }
}

/**
 * Получить случайный ответ "да/нет/может быть" с GIF.
 * Заглушка — реальная реализация в коммите №18.
 */
class GetYesNoAnswerUseCase(private val api: YesNoApi) {
    suspend operator fun invoke(): YesNoResponse? {
        return null
    }
}
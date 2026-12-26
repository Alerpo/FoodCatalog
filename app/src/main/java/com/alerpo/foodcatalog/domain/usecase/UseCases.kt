package com.alerpo.foodcatalog.domain.usecase

import com.alerpo.foodcatalog.data.api.YesNoApi
import com.alerpo.foodcatalog.data.api.dto.YesNoResponse
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Cases (Domain-слой).
 *
 * Каждый класс — одна бизнес-операция. Use Cases не знают о Retrofit, Room
 * и Compose: они работают только с ProductRepository (интерфейс) и YesNoApi.
 *
 * Возвращают доменные модели (Product) или Flow<List<Product>>, чтобы
 * Presentation-слой не зависел от DTO/Entity.
 */

/** Поиск продуктов по названию через Search API v1. */
class GetProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(query: String): List<Product> =
        repository.searchProducts(query)
}

/** Популярные продукты для начальной загрузки каталога. */
class GetPopularProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(): List<Product> =
        repository.getPopularProducts()
}

/** Полные детали продукта по штрихкоду (null — если не найден). */
class GetProductDetailsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(code: String): Product? =
        repository.getProductDetails(code)
}

/** Реактивный поток избранного из Room. */
class GetFavoritesUseCase(private val repository: ProductRepository) {
    operator fun invoke(): Flow<List<Product>> =
        repository.getFavoriteProducts()
}

/**
 * Переключить «в избранном».
 *
 * @param isFavorite ТЕКУЩЕЕ состояние: если true — удаляем, если false — добавляем.
 */
class ToggleFavoriteUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(product: Product, isFavorite: Boolean) {
        if (isFavorite) repository.removeFromFavorites(product.code)
        else repository.addToFavorites(product)
    }
}

/** Случайный ответ «да/нет/может быть» с GIF (yesno.wtf). */
class GetYesNoAnswerUseCase(private val api: YesNoApi) {
    suspend operator fun invoke(): YesNoResponse? = api.getAnswer()
}
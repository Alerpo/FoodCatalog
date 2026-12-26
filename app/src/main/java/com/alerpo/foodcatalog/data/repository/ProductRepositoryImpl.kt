package com.alerpo.foodcatalog.data.repository

import com.alerpo.foodcatalog.data.api.FoodFactsApi
import com.alerpo.foodcatalog.data.db.ProductDao
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

/**
 * Реализация ProductRepository (Data-слой).
 *
 * Полная реализация — в коммите №14.
 * Сейчас заглушка с пустыми методами, чтобы AppDependencies и Use Cases
 * компилировались до готовности Data-слоя.
 *
 * В коммите №14 здесь появится:
 * - Маппинг DTO → Domain (через extension-функции из Mappers.kt)
 * - Маппинг Domain → Entity (для сохранения в БД)
 * - Маппинг Entity → Domain (для чтения из БД)
 * - Обработка ошибок сети (try/catch → IOException)
 */
class ProductRepositoryImpl(
    private val foodFactsApi: FoodFactsApi,
    private val productDao: ProductDao
) : ProductRepository {

    override suspend fun searchProducts(query: String): List<Product> {
        return emptyList() // TODO: реализовать в коммите №14
    }

    override suspend fun getPopularProducts(): List<Product> {
        return emptyList() // TODO: реализовать в коммите №14
    }

    override suspend fun getProductDetails(code: String): Product? {
        return null // TODO: реализовать в коммите №14
    }

    override fun getFavoriteProducts(): Flow<List<Product>> {
        return kotlinx.coroutines.flow.flowOf(emptyList()) // TODO: реализовать в коммите №14
    }

    override suspend fun isFavorite(code: String): Boolean {
        return false // TODO: реализовать в коммите №14
    }

    override suspend fun addToFavorites(product: Product) {
        // TODO: реализовать в коммите №14
    }

    override suspend fun removeFromFavorites(code: String) {
        // TODO: реализовать в коммите №14
    }
}
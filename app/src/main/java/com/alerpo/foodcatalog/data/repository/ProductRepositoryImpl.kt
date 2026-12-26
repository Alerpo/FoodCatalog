package com.alerpo.foodcatalog.data.repository

import com.alerpo.foodcatalog.data.api.FoodFactsApi
import com.alerpo.foodcatalog.data.db.ProductDao
import com.alerpo.foodcatalog.domain.model.Product
import com.alerpo.foodcatalog.domain.model.toDomain
import com.alerpo.foodcatalog.domain.model.toEntity
import com.alerpo.foodcatalog.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

/**
 * Реализация ProductRepository (Data-слой).
 *
 * Объединяет два источника данных:
 * - сеть (FoodFactsApi) — поиск, популярные, детали;
 * - локальная БД (ProductDao) — избранное.
 *
 * Маппинг DTO → Domain и Domain → Entity выполняется через extension-функции
 * из domain/model/Mappers.kt. Сетевые исключения (IOException, HttpException)
 * пробрасываются наверх — ViewModel ловит их и показывает состояние Error.
 */
class ProductRepositoryImpl(
    private val foodFactsApi: FoodFactsApi,
    private val productDao: ProductDao
) : ProductRepository {

    override suspend fun searchProducts(query: String): List<Product> {
        val response = foodFactsApi.searchProducts(searchTerms = query)
        return response.products.orEmpty().map { it.toDomain() }
    }

    override suspend fun getPopularProducts(): List<Product> {
        val response = foodFactsApi.getPopularProducts()
        return response.products.orEmpty().map { it.toDomain() }
    }

    override suspend fun getProductDetails(code: String): Product? {
        return try {
            val response = foodFactsApi.getProductDetails(code)
            response.product?.toDomain()
        } catch (e: HttpException) {
            // 404 — продукт не найден в базе OFF, это не сетевая ошибка
            if (e.code() == 404) null else throw e
        }
    }

    override fun getFavoriteProducts(): Flow<List<Product>> =
        productDao.getAllFavorites().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun isFavorite(code: String): Boolean =
        productDao.getProductByCode(code) != null

    override suspend fun addToFavorites(product: Product) {
        productDao.insertFavorite(product.toEntity())
    }

    override suspend fun removeFromFavorites(code: String) {
        productDao.deleteFavoriteByCode(code)
    }
}
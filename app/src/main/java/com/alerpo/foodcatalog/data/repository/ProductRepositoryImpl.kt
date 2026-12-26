package com.alerpo.foodcatalog.data.repository

import com.alerpo.foodcatalog.data.api.FoodFactsApi
import com.alerpo.foodcatalog.data.db.ProductDao
import com.alerpo.foodcatalog.domain.repository.ProductRepository

/**
 * Реализация ProductRepository (коммит №14 — полная версия).
 * Пока заглушка, чтобы AppDependencies компилировался.
 */
class ProductRepositoryImpl(
    private val foodFactsApi: FoodFactsApi,
    private val productDao: ProductDao
) : ProductRepository
package com.alerpo.foodcatalog.domain.usecase

import com.alerpo.foodcatalog.data.api.YesNoApi
import com.alerpo.foodcatalog.domain.repository.ProductRepository

// Заглушки, чтобы AppDependencies компилировался.
// Полные реализации — в коммитах №15–18.

class GetProductsUseCase(private val repository: ProductRepository)

class GetProductDetailsUseCase(private val repository: ProductRepository)

class ToggleFavoriteUseCase(private val repository: ProductRepository)

class GetYesNoAnswerUseCase(private val api: YesNoApi)
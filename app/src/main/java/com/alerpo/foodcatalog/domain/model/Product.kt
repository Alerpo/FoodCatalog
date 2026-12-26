package com.alerpo.foodcatalog.domain.model

/**
 * Доменная модель продукта.
 *
 * Используется во всех слоях приложения (UI, Use Cases, Repository).
 * Не зависит от Room (Entity) или Retrofit (DTO) — это "чистая" модель.
 *
 * Поля nullable, т.к. API может не вернуть данные.
 * Нутриенты (proteins, fat, carbs, sugars, salt) заполняются только
 * при загрузке деталей продукта (ProductDetailsDto), в списке они null.
 */
data class Product(
    val code: String,
    val productName: String?,
    val brands: String?,
    val imageUrl: String?,
    val nutriscoreGrade: String?,
    val ingredientsText: String?,
    val calories: Double?,
    val proteins: Double?,
    val fat: Double?,
    val carbohydrates: Double?,
    val sugars: Double?,
    val salt: Double?
)
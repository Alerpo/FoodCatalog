package com.alerpo.foodcatalog.data.api.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Ответ эндпоинта api/v2/product/{code} (Search API v2, детали).
 *
 * Обёртка: { "status": 1, "status_verbose": "...", "product": { ... } }
 */
@JsonClass(generateAdapter = true)
data class ProductDetailsResponse(
    @Json(name = "status") val status: Int?,
    @Json(name = "status_verbose") val statusVerbose: String?,
    @Json(name = "product") val product: ProductDetailsDto?
)

/**
 * Полные сведения о продукте для экрана деталей.
 *
 * nutrition_grades — буква Nutri-Score ("a".."e").
 * ingredients_text — текст ингредиентов (может быть на любом языке).
 * nutriments — карта значений на 100 г. Ключи snake_case с дефисами,
 * поэтому храним как Map, а не как поля data class.
 */
@JsonClass(generateAdapter = true)
data class ProductDetailsDto(
    @Json(name = "code") val code: String,
    @Json(name = "product_name") val productName: String?,
    @Json(name = "brands") val brands: String?,
    @Json(name = "image_front_url") val imageFrontUrl: String?,
    @Json(name = "nutrition_grades") val nutritionGrades: String?,
    @Json(name = "ingredients_text") val ingredientsText: String?,
    @Json(name = "nutriments") val nutriments: Map<String, Double?>?
) {
    /**
     * Безопасный доступ к значению нутриента на 100 г.
     * Возвращает null, если ключ отсутствует или значение null.
     */
    fun nutrient(key: String): Double? = nutriments?.get(key)

    companion object {
        // Ключи nutriments, которые реально используем в UI
        const val KEY_KCAL = "energy-kcal_100g"
        const val KEY_PROTEINS = "proteins_100g"
        const val KEY_FAT = "fat_100g"
        const val KEY_CARBS = "carbohydrates_100g"
        const val KEY_SUGARS = "sugars_100g"
        const val KEY_SALT = "salt_100g"
        const val KEY_FIBER = "fiber_100g"
    }
}
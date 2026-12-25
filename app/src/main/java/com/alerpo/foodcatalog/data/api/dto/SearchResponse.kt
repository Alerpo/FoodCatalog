package com.alerpo.foodcatalog.data.api.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Ответ эндпоинта cgi/search.pl (Search API v1).
 *
 * Поля сделаны nullable, чтобы Moshi не падал, если сервер
 * вернёт неполный JSON (например, при rate-limit или ошибке).
 */
@JsonClass(generateAdapter = true)
data class SearchResponse(
    @Json(name = "count") val count: Int?,
    @Json(name = "page") val page: Int?,
    @Json(name = "page_size") val pageSize: Int?,
    @Json(name = "page_count") val pageCount: Int?,
    @Json(name = "products") val products: List<ProductSearchDto>?
)

/**
 * Продукт в выдаче поиска.
 *
 * Запрашиваем только нужные поля через параметр `fields`,
 * поэтому в DTO нет остальных полей продукта.
 *
 * nutrition_grades — буква Nutri-Score: "a", "b", "c", "d", "e".
 */
@JsonClass(generateAdapter = true)
data class ProductSearchDto(
    @Json(name = "code") val code: String,
    @Json(name = "product_name") val productName: String?,
    @Json(name = "brands") val brands: String?,
    @Json(name = "image_front_url") val imageFrontUrl: String?,
    @Json(name = "nutrition_grades") val nutritionGrades: String?
)
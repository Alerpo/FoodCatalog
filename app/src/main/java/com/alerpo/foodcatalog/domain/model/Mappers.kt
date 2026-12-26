package com.alerpo.foodcatalog.domain.model

import com.alerpo.foodcatalog.data.api.dto.ProductDetailsDto
import com.alerpo.foodcatalog.data.api.dto.ProductSearchDto
import com.alerpo.foodcatalog.data.db.ProductEntity
import com.alerpo.foodcatalog.data.api.dto.ProductDetailsDto.Companion.KEY_CARBS
import com.alerpo.foodcatalog.data.api.dto.ProductDetailsDto.Companion.KEY_FAT
import com.alerpo.foodcatalog.data.api.dto.ProductDetailsDto.Companion.KEY_KCAL
import com.alerpo.foodcatalog.data.api.dto.ProductDetailsDto.Companion.KEY_PROTEINS
import com.alerpo.foodcatalog.data.api.dto.ProductDetailsDto.Companion.KEY_SALT
import com.alerpo.foodcatalog.data.api.dto.ProductDetailsDto.Companion.KEY_SUGARS

/**
 * Мапперы для преобразования между слоями данных.
 *
 * DTO → Domain: при получении данных из сети
 * Domain → Entity: при сохранении в БД
 * Entity → Domain: при чтении из БД
 */

// ==================== DTO → Domain ====================

/**
 * Маппинг продукта из списка поиска (минимальный набор полей).
 * Нутриенты не заполняются — они будут загружены при открытии деталей.
 */
fun ProductSearchDto.toDomain(): Product = Product(
    code = code,
    productName = productName,
    brands = brands,
    imageUrl = imageFrontUrl,
    nutriscoreGrade = nutritionGrades?.uppercase(),
    ingredientsText = null,
    calories = null,
    proteins = null,
    fat = null,
    carbohydrates = null,
    sugars = null,
    salt = null
)

/**
 * Маппинг продукта из деталей (полный набор полей + нутриенты).
 */
fun ProductDetailsDto.toDomain(): Product = Product(
    code = code,
    productName = productName,
    brands = brands,
    imageUrl = imageFrontUrl,
    nutriscoreGrade = nutritionGrades?.uppercase(),
    ingredientsText = ingredientsText,
    calories = nutrient(KEY_KCAL),
    proteins = nutrient(KEY_PROTEINS),
    fat = nutrient(KEY_FAT),
    carbohydrates = nutrient(KEY_CARBS),
    sugars = nutrient(KEY_SUGARS),
    salt = nutrient(KEY_SALT)
)

// ==================== Domain → Entity ====================

/**
 * Маппинг доменной модели в сущность Room для сохранения в БД.
 * Сохраняем только поля, нужные для карточки в избранном.
 * Нутриенты не храним — они загружаются с сервера при открытии деталей.
 */
fun Product.toEntity(): ProductEntity = ProductEntity(
    code = code,
    productName = productName,
    brands = brands,
    imageUrl = imageUrl,
    nutriscoreGrade = nutriscoreGrade,
    ingredientsText = ingredientsText,
    calories = calories,
    proteins = proteins,
    fat = fat,
    carbohydrates = carbohydrates,
    sugars = sugars,
    salt = salt
)

// ==================== Entity → Domain ====================

/**
 * Маппинг сущности Room в доменную модель для отображения в UI.
 */
fun ProductEntity.toDomain(): Product = Product(
    code = code,
    productName = productName,
    brands = brands,
    imageUrl = imageUrl,
    nutriscoreGrade = nutriscoreGrade,
    ingredientsText = ingredientsText,
    calories = calories,
    proteins = proteins,
    fat = fat,
    carbohydrates = carbohydrates,
    sugars = sugars,
    salt = salt
)
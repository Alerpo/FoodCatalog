package com.alerpo.foodcatalog.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Сущность избранного продукта в локальной БД (Room).
 *
 * Таблица favorite_products хранит только продукты, добавленные
 * пользователем в избранное. Сам факт наличия записи = "в избранном".
 *
 * Нутриенты сохраняются, чтобы экран деталей можно было открыть офлайн
 * из избранного (сценарий 4 ТЗ). Если продукт добавлен до появления
 * этих полей (миграция 1→2), они будут null — в UI отобразится «—».
 */
@Entity(tableName = "favorite_products")
data class ProductEntity(
    @PrimaryKey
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
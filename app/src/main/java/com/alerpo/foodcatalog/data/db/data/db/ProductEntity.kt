package com.alerpo.foodcatalog.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Сущность избранного продукта в локальной БД (Room).
 *
 * Таблица favorite_products хранит только продукты, добавленные
 * пользователем в избранное. Сам факт наличия записи = "в избранном".
 * При удалении запись просто удаляется (DELETE), без soft-delete.
 *
 * Поле isFavorite убрано: оно избыточно, т.к. таблица содержит
 * только избранные продукты.
 *
 * Поле translatedIngredients убрано: функционал перевода ингредиентов
 * исключён из ТЗ для упрощения реализации.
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
    val calories: Double?
)
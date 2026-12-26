package com.alerpo.foodcatalog.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Локальная база данных приложения (Room).
 *
 * Хранит только избранные продукты. Офлайн-кэш сетевых ответов не реализуем
 * (см. ТЗ, п. 1.5): офлайн-режим работает только для избранного.
 *
 * version = 1, exportSchema = false — миграции не нужны (курсовая),
 * схема фиксирована. Если в будущем добавим поля в ProductEntity,
 * придётся увеличить version и написать Migration.
 *
 * Room автоматически генерирует AppDatabase_Impl.java при компиляции.
 */
@Database(
    entities = [ProductEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Получить DAO для работы с таблицой favorite_products.
     *
     * Room генерирует реализацию ProductDao (ProductDao_Impl) автоматически.
     * Метод абстрактный — реализация создаётся во время компиляции.
     */
    abstract fun productDao(): ProductDao
}
package com.alerpo.foodcatalog.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс доступа к таблице favorite_products.
 *
 * Room автоматически генерирует реализацию этого интерфейса
 * (ProductDao_Impl) на этапе компиляции через KSP.
 *
 * Все методы, работающие с БД, объявлены как suspend или возвращают Flow,
 * чтобы не блокировать главный поток (Room сам переключает их на IO-диспетчер).
 */
@Dao
interface ProductDao {

    /**
     * Получить все избранные продукты как реактивный поток.
     *
     * Room автоматически переиздаёт Flow при любом изменении таблицы
     * (insert/delete). Это позволяет UI (FavoritesScreen) обновляться
     * без явных вызовов refresh.
     *
     * Сортировка по дате добавления не нужна — в Entity нет поля createdAt,
     * поэтому порядок определяется порядком вставки (последний добавленный
     * обычно в конце списка). Если потребуется сортировка — добавим поле
     * addedAt: Long в ProductEntity и ORDER BY addedAt DESC.
     */
    @Query("SELECT * FROM favorite_products ORDER BY code ASC")
    fun getAllFavorites(): Flow<List<ProductEntity>>

    /**
     * Получить один продукт по штрихкоду.
     *
     * Используется для проверки, добавлен ли продукт в избранное
     * (например, чтобы отобразить кнопку-сердечко в DetailsScreen).
     * Возвращает null, если продукт не найден.
     */
    @Query("SELECT * FROM favorite_products WHERE code = :code LIMIT 1")
    suspend fun getProductByCode(code: String): ProductEntity?

    /**
     * Добавить продукт в избранное.
     *
     * OnConflictStrategy.REPLACE: если продукт с таким code уже есть,
     * он будет перезаписан (например, если обновились данные с сервера).
     * Это безопаснее, чем ABORT (который кинет исключение) или IGNORE
     * (который молча проигнорирует обновление).
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(product: ProductEntity)

    /**
     * Удалить продукт из избранного по объекту.
     *
     * Room сам найдёт запись по @PrimaryKey (code) и удалит её.
     * Используется в Swipe-to-dismiss на FavoritesScreen.
     */
    @Delete
    suspend fun deleteFavorite(product: ProductEntity)

    /**
     * Удалить продукт из избранного по штрихкоду.
     *
     * Альтернатива deleteFavorite, когда у нас есть только code
     * (например, при удалении из DetailsScreen без загрузки полного объекта).
     * Возвращает количество удалённых строк (0 или 1).
     */
    @Query("DELETE FROM favorite_products WHERE code = :code")
    suspend fun deleteFavoriteByCode(code: String): Int
}
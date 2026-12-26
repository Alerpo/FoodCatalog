package com.alerpo.foodcatalog.domain.repository

import com.alerpo.foodcatalog.domain.model.Product
import kotlinx.coroutines.flow.Flow

/**
 * Контракт репозитория (Domain-слой).
 *
 * Абстрагирует источники данных (сеть + локальная БД) от бизнес-логики.
 * Use Cases работают только с этим интерфейсом, не зная о Retrofit/Room.
 *
 * Все методы возвращают доменную модель Product, а не DTO или Entity.
 * Маппинг происходит внутри реализации ProductRepositoryImpl (Data-слой).
 *
 * Методы, работающие с сетью, могут бросать IOException при проблемах
 * с подключением. Use Cases должны обрабатывать это через try/catch
 * и возвращать Result или состояние Error в UI.
 */
interface ProductRepository {

    /**
     * Поиск продуктов по названию (полнотекстовый поиск через Search API v1).
     *
     * @param query строка поиска (например, "Nutella", "Coca-Cola")
     * @return список найденных продуктов (максимум 20, как задано в API)
     * @throws IOException при проблемах с сетью
     */
    suspend fun searchProducts(query: String): List<Product>

    /**
     * Получить популярные продукты для начальной загрузки каталога.
     *
     * Используется при первом открытии приложения, когда пользователь
     * ещё не ввёл поисковый запрос.
     *
     * @return список популярных продуктов (отсортирован по popularity_key)
     * @throws IOException при проблемах с сетью
     */
    suspend fun getPopularProducts(): List<Product>

    /**
     * Получить полную информацию о продукте по штрихкоду.
     *
     * Запрашивает детали через api/v2/product/{code}, включая
     * ингредиенты и все нутриенты.
     *
     * @param code штрихкод продукта (например, "3017620422003")
     * @return продукт с заполненными полями, или null если не найден
     * @throws IOException при проблемах с сетью
     */
    suspend fun getProductDetails(code: String): Product?

    /**
     * Получить все избранные продукты как реактивный поток.
     *
     * Room автоматически переиздаёт Flow при любом изменении таблицы
     * favorite_products (insert/delete). Это позволяет FavoritesScreen
     * обновляться без явных вызовов refresh.
     *
     * @return Flow списка избранных продуктов
     */
    fun getFavoriteProducts(): Flow<List<Product>>

    /**
     * Проверить, добавлен ли продукт в избранное.
     *
     * Используется в DetailsViewModel для отображения состояния
     * кнопки-сердечка (заполненное/пустое).
     *
     * @param code штрихкод продукта
     * @return true если продукт есть в таблице favorite_products
     */
    suspend fun isFavorite(code: String): Boolean

    /**
     * Добавить продукт в избранное.
     *
     * Сохраняет ProductEntity в таблицу favorite_products через Room.
     * Если продукт с таким code уже есть — перезаписывает (OnConflictStrategy.REPLACE).
     *
     * @param product доменная модель продукта для сохранения
     */
    suspend fun addToFavorites(product: Product)

    /**
     * Удалить продукт из избранного.
     *
     * Удаляет запись из таблицы favorite_products по штрихкоду.
     *
     * @param code штрихкод продукта для удаления
     */
    suspend fun removeFromFavorites(code: String)
}
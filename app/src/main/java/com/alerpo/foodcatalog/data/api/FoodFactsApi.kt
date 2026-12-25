package com.alerpo.foodcatalog.data.api

import com.alerpo.foodcatalog.data.api.dto.SearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Сетевой интерфейс для Open Food Facts (Search API v1).
 *
 * Используем cgi/search.pl, а НЕ /api/v2/search, потому что
 * v2 не поддерживает полнотекстовый поиск по search_terms.
 *
 * Базовый URL (https://world.openfoodfacts.org/) задаётся
 * в Retrofit при конфигурации (см. коммит №11).
 */
interface FoodFactsApi {

    /**
     * Полнотекстовый поиск по названию продукта.
     *
     * @param searchTerms строка поиска (например, "Nutella")
     */
    @GET("cgi/search.pl")
    suspend fun searchProducts(
        @Query("search_terms") searchTerms: String,
        @Query("search_simple") searchSimple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("fields") fields: String = FIELDS_SEARCH,
        @Query("lc") lc: String = "ru",
        @Query("sort_by") sortBy: String = "popularity_key"
    ): SearchResponse

    /**
     * Начальная загрузка каталога: популярные продукты без поискового запроса.
     * (search_terms не передаём — сервер вернёт всё, отсортированное по popularity)
     */
    @GET("cgi/search.pl")
    suspend fun getPopularProducts(
        @Query("search_simple") searchSimple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("fields") fields: String = FIELDS_SEARCH,
        @Query("lc") lc: String = "ru",
        @Query("sort_by") sortBy: String = "popularity_key"
    ): SearchResponse

    companion object {
        /** Минимальный набор полей для карточки в списке. */
        const val FIELDS_SEARCH =
            "code,product_name,brands,image_front_url,nutrition_grades"
    }
}
package com.alerpo.foodcatalog.data.api

import com.alerpo.foodcatalog.data.api.dto.ProductDetailsResponse
import com.alerpo.foodcatalog.data.api.dto.SearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface FoodFactsApi {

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

    @GET("api/v2/product/{code}")
    suspend fun getProductDetails(
        @Path("code") code: String,
        @Query("lc") lc: String = "ru"
    ): ProductDetailsResponse

    companion object {
        const val FIELDS_SEARCH =
            "code,product_name,brands,image_front_url,nutrition_grades"
    }
}
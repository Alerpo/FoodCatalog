package com.alerpo.foodcatalog.di

import android.content.Context
import androidx.room.Room
import com.alerpo.foodcatalog.data.api.FoodFactsApi
import com.alerpo.foodcatalog.data.api.YesNoApi
import com.alerpo.foodcatalog.data.db.AppDatabase
import com.alerpo.foodcatalog.data.db.ProductDao
import com.alerpo.foodcatalog.data.repository.ProductRepositoryImpl
import com.alerpo.foodcatalog.domain.repository.ProductRepository
import com.alerpo.foodcatalog.domain.usecase.GetProductDetailsUseCase
import com.alerpo.foodcatalog.domain.usecase.GetProductsUseCase
import com.alerpo.foodcatalog.domain.usecase.GetYesNoAnswerUseCase
import com.alerpo.foodcatalog.domain.usecase.ToggleFavoriteUseCase
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import com.alerpo.foodcatalog.domain.usecase.GetFavoritesUseCase
import com.alerpo.foodcatalog.domain.usecase.GetPopularProductsUseCase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Ручной контейнер зависимостей (DI).
 *
 * Замена Dagger Hilt (см. ТЗ, п. 1.3 — для курсовой выбран ручной DI
 * через ViewModelProvider.Factory, как на лабораторных работах).
 *
 * Все зависимости создаются лениво (by lazy) — только при первом обращении.
 * Это экономит память при старте приложения.
 *
 * Содержит:
 * - 3 сетевых клиента (FoodFacts, YesNo, Translation) с разными base URL
 * - 1 локальную БД (Room)
 * - 1 репозиторий
 * - 4 Use Case'а
 */
class AppDependencies(private val context: Context) {

    // ==================== Moshi (один на все API) ====================

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())  // reflection-адаптер для data class
            .build()
    }

    // ==================== OkHttp (один на все API) ====================

    /**
     * Общий OkHttpClient с User-Agent и логированием.
     *
     * User-Agent обязателен для Open Food Facts (см. api.yaml, security.userAgentAuth).
     * Для yesno.wtf и MyMemory он не нужен, но безвреден.
     */
    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("User-Agent", USER_AGENT)
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    // ==================== Retrofit (3 разных base URL) ====================

    private val foodFactsRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_FOOD_FACTS)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val yesNoRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_YES_NO)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    // ==================== API-интерфейсы ====================

    val foodFactsApi: FoodFactsApi by lazy {
        foodFactsRetrofit.create(FoodFactsApi::class.java)
    }

    val yesNoApi: YesNoApi by lazy {
        yesNoRetrofit.create(YesNoApi::class.java)
    }

    // ==================== Room (БД) ====================

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            DATABASE_NAME
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    val productDao: ProductDao by lazy {
        database.productDao()
    }

    // ==================== Repository ====================

    val productRepository: ProductRepository by lazy {
        ProductRepositoryImpl(
            foodFactsApi = foodFactsApi,
            productDao = productDao
        )
    }

    // ==================== Use Cases ====================

    val getProductsUseCase: GetProductsUseCase by lazy {
        GetProductsUseCase(productRepository)
    }

    val getProductDetailsUseCase: GetProductDetailsUseCase by lazy {
        GetProductDetailsUseCase(productRepository)
    }

    val toggleFavoriteUseCase: ToggleFavoriteUseCase by lazy {
        ToggleFavoriteUseCase(productRepository)
    }

    val getYesNoAnswerUseCase: GetYesNoAnswerUseCase by lazy {
        GetYesNoAnswerUseCase(yesNoApi)
    }

    val getPopularProductsUseCase: GetPopularProductsUseCase by lazy {
        GetPopularProductsUseCase(productRepository)
    }

    val getFavoritesUseCase: GetFavoritesUseCase by lazy {
        GetFavoritesUseCase(productRepository)
    }

    companion object {
        const val BASE_URL_FOOD_FACTS = "https://world.openfoodfacts.org/"
        const val BASE_URL_YES_NO = "https://yesno.wtf/"
        const val DATABASE_NAME = "food_catalog.db"
        const val USER_AGENT = "FoodCatalog/0.1 (Android; alerpo000@gmail.com)"

        /**
         * Миграция схемы 1 → 2: добавлены нутриенты в favorite_products,
         * чтобы детали избранного открывались офлайн полностью.
         * Существующие строки получат NULL — в UI это «—».
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE favorite_products ADD COLUMN proteins REAL")
                db.execSQL("ALTER TABLE favorite_products ADD COLUMN fat REAL")
                db.execSQL("ALTER TABLE favorite_products ADD COLUMN carbohydrates REAL")
                db.execSQL("ALTER TABLE favorite_products ADD COLUMN sugars REAL")
                db.execSQL("ALTER TABLE favorite_products ADD COLUMN salt REAL")
            }
        }
    }
}
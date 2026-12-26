package com.alerpo.foodcatalog

import android.app.Application
import com.alerpo.foodcatalog.di.AppDependencies

/**
 * Кастомный Application-класс.
 *
 * Используется вместо Dagger Hilt для ручной инициализации
 * контейнера зависимостей (AppDependencies).
 *
 * Регистрируется в AndroidManifest.xml через android:name=".FoodCatalogApplication".
 */
class FoodCatalogApplication : Application() {

    /**
     * Глобальный контейнер зависимостей.
     *
     * Создаётся один раз при старте приложения (lazy — при первом обращении).
     * Доступен из любой точки через (application as FoodCatalogApplication).dependencies.
     */
    val dependencies: AppDependencies by lazy {
        AppDependencies(this)
    }
}
package com.alerpo.foodcatalog

import android.app.Application
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.alerpo.foodcatalog.di.AppDependencies

/**
 * Кастомный Application-класс.
 *
 * 1. Ручной DI-контейнер (AppDependencies) — вместо Dagger Hilt.
 * 2. Реализует ImageLoaderFactory — Coil автоматически подхватит этот лоадер,
 *    и GIF-анимации (yesno.wtf) начнут проигрываться.
 *
 * Coil 2.x выбирает декодер по API:
 * - Android 9+ (API 28+): ImageDecoderDecoder (системный, быстрый);
 * - Android 8.1 (API 27): GifDecoder (на android.graphics.Movie).
 */
class FoodCatalogApplication : Application(), ImageLoaderFactory {

    /** Глобальный контейнер зависимостей. Создаётся лениво при первом обращении. */
    val dependencies: AppDependencies by lazy {
        AppDependencies(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}
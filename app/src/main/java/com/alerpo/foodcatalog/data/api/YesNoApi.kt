package com.alerpo.foodcatalog.data.api

import com.alerpo.foodcatalog.data.api.dto.YesNoResponse
import retrofit2.http.GET

/**
 * Сетевой интерфейс для yesno.wtf (бонусный экран «Да или Нет?»).
 *
 * ВНИМАНИЕ: у этого API ДРУГОЙ базовый URL, чем у FoodFactsApi
 * (https://yesno.wtf/ вместо https://world.openfoodfacts.org/).
 * Поэтому в AppDependencies (коммит №11) для него создаётся
 * отдельный Retrofit-экземпляр.
 *
 * Параметр ?format=json не передаём — API по умолчанию отдаёт JSON.
 */
interface YesNoApi {

    /**
     * Получить случайный ответ «да/нет/может быть» с GIF-картинкой.
     *
     * Возвращает новый случайный ответ при каждом вызове
     * (серверная логика рандомизации, на клиенте кэш не нужен).
     */
    @GET("api")
    suspend fun getAnswer(): YesNoResponse
}
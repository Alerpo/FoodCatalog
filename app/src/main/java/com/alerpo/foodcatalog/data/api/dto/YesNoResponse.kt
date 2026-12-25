package com.alerpo.foodcatalog.data.api.dto

import com.squareup.moshi.JsonClass

/**
 * Ответ эндпоинта https://yesno.wtf/api.
 *
 * API всегда возвращает три поля в одном и том же формате:
 * {
 *   "answer": "yes" | "no" | "maybe",
 *   "forced": false,
 *   "image": "https://yesno.wtf/assets/yes/1-....gif"
 * }
 *
 * Поля сделаны обязательными: контракт API стабилен и не меняется.
 * Любые сетевые ошибки перехватываются на уровне репозитория
 * (try/catch -> Result), а не здесь.
 */
@JsonClass(generateAdapter = true)
data class YesNoResponse(
    val answer: String,
    val forced: Boolean,
    val image: String
)
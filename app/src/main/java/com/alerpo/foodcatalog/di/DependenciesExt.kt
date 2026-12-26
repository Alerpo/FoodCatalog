package com.alerpo.foodcatalog.di

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.alerpo.foodcatalog.FoodCatalogApplication

/**
 * Compose-хелпер для получения AppDependencies из контекста.
 *
 * Использование:
 *   val deps = LocalAppDependencies.current
 *   val viewModel: CatalogViewModel = viewModel(factory = CatalogViewModelFactory(deps))
 *
 * В preview-режиме (LocalInspectionMode) возвращает null, чтобы
 * @Preview не падал из-за отсутствия Application.
 */
@Composable
fun getDependencies(): AppDependencies? {
    val context = LocalContext.current
    if (LocalInspectionMode.current) return null
    return (context.applicationContext as FoodCatalogApplication).dependencies
}
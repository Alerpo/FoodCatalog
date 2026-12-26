package com.alerpo.foodcatalog.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.alerpo.foodcatalog.ui.screens.catalog.CatalogScreen
import com.alerpo.foodcatalog.ui.screens.details.DetailsScreen
import com.alerpo.foodcatalog.ui.screens.favorites.FavoritesScreen

/**
 * Корневой навигационный граф приложения.
 *
 * Структура:
 * - startDestination = "catalog"
 * - нижнее меню (BottomBar) показывается только на трёх вкладках
 *   (catalog / favorites / yesno), на экране деталей скрыто;
 * - "details/{code}" — детали, code передаётся path-аргументом.
 *
 * На этом коммите (18) вместо реальных экранов стоят PlaceholderScreen,
 * чтобы проект компилировался до появления экранов (коммиты 21, 23, 24, 25).
 * В каждом из этих коммитов заменяем ровно одну заглушку.
 */
@Composable
fun FoodCatalogApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in Screen.bottomBarRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomBar(navController = navController, currentRoute = currentRoute)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Catalog.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Catalog.route) {
                CatalogScreen(
                    onProductClick = { code ->
                        navController.navigate(Screen.Details.createRoute(code))
                    }
                )
            }

            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    onProductClick = { code ->
                        navController.navigate(Screen.Details.createRoute(code))
                    }
                )
            }

            composable(Screen.YesNo.route) {
                // TODO(коммит 25): YesNoScreen()
                PlaceholderScreen("Да или Нет?")
            }

            composable(
                route = Screen.Details.route,
                arguments = listOf(navArgument("code") { type = NavType.StringType })
            ) { entry ->
                val code = entry.arguments?.getString("code").orEmpty()
                DetailsScreen(
                    code = code,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

/** Временная заглушка для экранов до их реализации. */
@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}
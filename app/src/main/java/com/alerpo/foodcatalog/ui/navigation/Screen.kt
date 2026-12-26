package com.alerpo.foodcatalog.ui.navigation

/**
 * Маршруты Navigation Compose.
 *
 * Три вкладки нижнего меню + экран деталей, который открывается
 * поверх каталога или избранного и не показывается в BottomBar.
 *
 * code в Details передаётся как path-аргумент: "details/3017620422003".
 */
sealed class Screen(val route: String) {

    object Catalog : Screen("catalog")

    object Favorites : Screen("favorites")

    object YesNo : Screen("yesno")

    object Details : Screen("details/{code}") {
        fun createRoute(code: String) = "details/$code"
    }

    companion object {
        /** Маршруты, на которых показывается нижнее меню. */
        val bottomBarRoutes = setOf(
            Catalog.route,
            Favorites.route,
            YesNo.route
        )
    }
}
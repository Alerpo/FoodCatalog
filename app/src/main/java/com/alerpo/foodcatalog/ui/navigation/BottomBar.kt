package com.alerpo.foodcatalog.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

private data class BottomBarItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

/**
 * Нижнее меню навигации (Material 3 NavigationBar).
 *
 * Три вкладки: Каталог, Избранное, Да или Нет?.
 * На экране деталей не показывается (управляется из AppNavHost).
 *
 * При переключении вкладок используется стандартный для нижнего меню
 * паттерн: popUpTo(startDestination) + saveState/restoreState, чтобы
 * не копить стек и сохранять состояние вкладок.
 */
@Composable
fun BottomBar(
    navController: NavHostController,
    currentRoute: String?
) {
    val items = listOf(
        BottomBarItem(Screen.Catalog, "Каталог", Icons.Filled.Home),
        BottomBarItem(Screen.Favorites, "Избранное", Icons.Filled.Favorite),
        BottomBarItem(Screen.YesNo, "Да или Нет?", Icons.Filled.Star)
    )

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.screen.route,
                onClick = {
                    if (currentRoute != item.screen.route) {
                        navController.navigate(item.screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
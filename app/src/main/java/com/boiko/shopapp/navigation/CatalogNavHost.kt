package com.boiko.shopapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.boiko.shopapp.ui.screens.CatalogHomeScreen
import com.boiko.shopapp.ui.screens.ProductDetailsScreen
import com.boiko.shopapp.viewmodel.CatalogViewModel

/** ЛР2. Маршрути підекранів вкладки «Каталог» */
sealed class CatalogRoute(val route: String) {
    data object Home : CatalogRoute("catalog_home")

    data object Details : CatalogRoute("product/{productId}") {
        const val ARG_ID = "productId"
        fun create(productId: Int) = "product/$productId"
    }
}

/**
 * ЛР2. Граф навігації вкладки «Каталог»:
 * головний підекран (розмітка ЛР1 + список ЛР3) → картка товару.
 * Кнопку та жест «Назад» NavHost обробляє автоматично.
 */
@Composable
fun CatalogNavHost(
    modifier: Modifier = Modifier,
    vm: CatalogViewModel = viewModel()
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = CatalogRoute.Home.route,
        modifier = modifier
    ) {
        composable(CatalogRoute.Home.route) {
            CatalogHomeScreen(
                items = vm.catalog,
                featured = vm.featuredProduct,
                onOpenProduct = { id -> navController.navigate(CatalogRoute.Details.create(id)) }
            )
        }
        composable(
            route = CatalogRoute.Details.route,
            arguments = listOf(navArgument(CatalogRoute.Details.ARG_ID) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(CatalogRoute.Details.ARG_ID) ?: 0
            ProductDetailsScreen(
                product = vm.findProduct(id),
                onBack = { navController.popBackStack() }
            )
        }
    }
}

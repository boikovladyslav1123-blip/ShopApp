package com.boiko.shopapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.boiko.shopapp.navigation.CatalogNavHost
import com.boiko.shopapp.ui.screens.CartScreen
import com.boiko.shopapp.ui.screens.ProfileScreen
import com.boiko.shopapp.ui.screens.WarehouseScreen
import com.boiko.shopapp.ui.theme.ShopAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopAppTheme {
                ShopApp()
            }
        }
    }
}

/** Вкладки головної навігації (ЛР1: власні елементи замість Home/Favorites/Profile) */
enum class ShopTab(val label: String, @DrawableRes val icon: Int) {
    CATALOG("Каталог", R.drawable.ic_store),
    CART("Кошик", R.drawable.ic_cart),
    PROFILE("Профіль", R.drawable.ic_person),
    WAREHOUSE("Склад", R.drawable.ic_inventory),   // ЛР4–5: БД Room + API
}

@PreviewScreenSizes
@Composable
fun ShopApp() {
    // rememberSaveable: вибрана вкладка зберігається при повороті екрана
    var selectedTab by rememberSaveable { mutableStateOf(ShopTab.CATALOG) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            ShopTab.entries.forEach { tab ->
                item(
                    selected = tab == selectedTab,
                    onClick = { selectedTab = tab },
                    icon = { Icon(painterResource(tab.icon), contentDescription = tab.label) },
                    label = { Text(tab.label) }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            val screenModifier = Modifier.padding(innerPadding)
            when (selectedTab) {
                ShopTab.CATALOG -> CatalogNavHost(screenModifier)     // ЛР2–3
                ShopTab.CART -> CartScreen(screenModifier)            // ЛР1: remember / rememberSaveable
                ShopTab.PROFILE -> ProfileScreen(screenModifier)      // ЛР1: ViewModel
                ShopTab.WAREHOUSE -> WarehouseScreen(screenModifier)  // ЛР4–5
            }
        }
    }
}

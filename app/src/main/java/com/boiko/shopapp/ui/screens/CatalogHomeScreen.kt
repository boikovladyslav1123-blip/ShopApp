package com.boiko.shopapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boiko.shopapp.model.Product

private val promos = listOf(
    "Натисніть «Акція дня», щоб побачити пропозицію",
    "−20 % на навушники Sonic X",
    "Безкоштовна доставка від 1000 ₴",
    "2 чохли за ціною одного",
)

/**
 * Головний підекран вкладки «Каталог».
 * ЛР1: мітка + кнопка «Акція дня» (вирівнювання по лівому краю, зверху).
 * ЛР2: кнопка «Товар дня →» — перехід на другий підекран.
 */
@Composable
fun CatalogHomeScreen(
    featured: Product,
    onOpenProduct: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var promoIndex by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            "ShopApp",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(promos[promoIndex], fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Обробник натискання змінює текст мітки
            Button(onClick = { promoIndex = promoIndex % (promos.size - 1) + 1 }) {
                Text("Акція дня")
            }
            OutlinedButton(onClick = { onOpenProduct(featured.id) }) {
                Text("Товар дня →")
            }
        }
    }
}

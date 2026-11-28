package com.boiko.shopapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boiko.shopapp.model.CatalogItem
import com.boiko.shopapp.model.CategoryStrip
import com.boiko.shopapp.model.Product
import com.boiko.shopapp.model.PromoBanner

/**
 * ЛР3. Список каталогу. Для кожного елемента вибирається розмітка
 * відповідно до типу даних; key і contentType допомагають Compose
 * правильно зберігати й повторно використовувати елементи.
 */
@Composable
fun CatalogList(
    items: List<CatalogItem>,
    onOpenProduct: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(
            items = items,
            key = { it.key },
            contentType = { it::class }
        ) { item ->
            when (item) {
                is Product -> ProductCard(item, onClick = { onOpenProduct(item.id) })
                is PromoBanner -> PromoBannerCard(item)
                is CategoryStrip -> CategoryStripRow(item)
            }
        }
    }
}

/* ---------- Розмітка 1: товар ---------- */
@Composable
fun ProductCard(product: Product, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // «Фото» товару — квадрат з першою літерою назви
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    product.title.take(1),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "${product.category} · ★ ${product.rating}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                formatPrice(product.price),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/* ---------- Розмітка 2: рекламний банер ---------- */
@Composable
fun PromoBannerCard(banner: PromoBanner, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(banner.color))
            .padding(20.dp)
    ) {
        Text("АКЦІЯ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.8f))
        Text(banner.title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text(banner.subtitle, fontSize = 14.sp, color = Color.White)
    }
}

/* ---------- Розмітка 3: горизонтальний список у вертикальному (завдання 9) ---------- */
@Composable
fun CategoryStripRow(strip: CategoryStrip, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(strip.title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(strip.categories) { name ->
                Text(
                    text = name,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

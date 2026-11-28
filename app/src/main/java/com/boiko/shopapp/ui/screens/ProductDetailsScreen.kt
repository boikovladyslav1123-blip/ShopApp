package com.boiko.shopapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boiko.shopapp.model.Product
import com.boiko.shopapp.ui.components.formatPrice

/** ЛР2. Другий підекран: картка товару (отримує id товару як аргумент маршруту) */
@Composable
fun ProductDetailsScreen(
    product: Product?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inCart by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← До каталогу") }

        if (product == null) {
            Text("Товар не знайдено", fontSize = 18.sp)
            return@Column
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                product.title.take(1),
                fontSize = 80.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(product.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            "${product.category} · ★ ${product.rating}",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(12.dp))
        Text(product.description, fontSize = 16.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            formatPrice(product.price),
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { inCart = !inCart }, modifier = Modifier.fillMaxWidth()) {
            Text(if (inCart) "Додано в кошик ✓" else "Додати в кошик")
        }
    }
}

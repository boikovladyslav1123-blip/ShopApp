package com.boiko.shopapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Кошик: дослідження remember та rememberSaveable.
 * Кількість товару зберігається двома способами — після повороту екрана
 * значення з remember скидається, а з rememberSaveable залишається.
 * Розмітка: картка по центру екрана, круглі кнопки 64 dp.
 */
@Composable
fun CartScreen(modifier: Modifier = Modifier) {
    var qtyRemember by remember { mutableIntStateOf(1) }
    var qtySaveable by rememberSaveable { mutableIntStateOf(1) }
    val price = 1299

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Навушники Sonic X", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("Кількість (remember): $qtyRemember", fontSize = 16.sp)
                Text(
                    "Кількість (rememberSaveable): $qtySaveable",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "До сплати: ${qtySaveable * price} ₴",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    FilledTonalButton(
                        onClick = {
                            if (qtyRemember > 1) qtyRemember--
                            if (qtySaveable > 1) qtySaveable--
                        },
                        modifier = Modifier.size(64.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("−", fontSize = 26.sp) }
                    Button(
                        onClick = {
                            qtyRemember++
                            qtySaveable++
                        },
                        modifier = Modifier.size(64.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("+", fontSize = 26.sp) }
                }
            }
        }
    }
}

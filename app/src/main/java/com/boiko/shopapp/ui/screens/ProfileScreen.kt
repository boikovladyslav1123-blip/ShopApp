package com.boiko.shopapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.boiko.shopapp.viewmodel.ProfileViewModel

/**
 * Профіль покупця. Розмітка: усе притиснуто до низу й правого краю,
 * кнопка на 70 % ширини. Стан зберігається у ProfileViewModel.
 */
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    vm: ProfileViewModel = viewModel()
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text("Мій профіль", fontSize = 18.sp, color = MaterialTheme.colorScheme.secondary)
        Text(
            "Бонуси: ${vm.bonus}",
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Рівень покупця: ${vm.level}", fontSize = 16.sp)
        Spacer(Modifier.height(16.dp))
        ElevatedButton(
            onClick = { vm.addBonus() },
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("Отримати бонус +50")
        }
    }
}

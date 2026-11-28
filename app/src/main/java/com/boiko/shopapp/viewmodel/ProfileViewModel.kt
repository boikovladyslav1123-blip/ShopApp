package com.boiko.shopapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * Стан профілю у ViewModel: бонуси не губляться
 * ні при повороті екрана, ні при перемиканні вкладок.
 */
class ProfileViewModel : ViewModel() {

    var bonus by mutableIntStateOf(0)
        private set

    /** Рівень покупця обчислюється з кількості бонусів */
    val level: String
        get() = when {
            bonus >= 300 -> "Золотий"
            bonus >= 150 -> "Срібний"
            else -> "Бронзовий"
        }

    fun addBonus() {
        bonus += 50
    }
}

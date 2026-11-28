package com.boiko.shopapp.ui.components

import java.util.Locale

/** Форматування ціни: 1299.0 → «1 299 ₴» */
fun formatPrice(price: Double): String =
    String.format(Locale.US, "%,.0f ₴", price).replace(',', ' ')

package com.boiko.shopapp.model

/** Товар магазину */
data class Product(
    val id: Int,
    val title: String,
    val category: String,
    val price: Double,
    val rating: Double,
    val description: String
)

package com.boiko.shopapp.model

/** Товар магазину (ЛР3: також елемент списку каталогу) */
data class Product(
    val id: Int,
    val title: String,
    val category: String,
    val price: Double,
    val rating: Double,
    val description: String
) : CatalogItem {
    override val key: String get() = "product_$id"
}

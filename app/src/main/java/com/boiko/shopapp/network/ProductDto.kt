package com.boiko.shopapp.network

import com.boiko.shopapp.db.ProductEntity
import com.google.gson.annotations.SerializedName

/**
 * ЛР5. DTO відповіді https://dummyjson.com/products
 * Відповідь — JSON-об'єкт з масивом products і загальною кількістю total.
 */
data class ProductsResponseDto(
    @SerializedName("products") val products: List<RemoteProductDto>,
    @SerializedName("total") val total: Int
)

data class RemoteProductDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("category") val category: String,
    @SerializedName("price") val price: Double,
    @SerializedName("stock") val stock: Int
)

/** Перетворення DTO → сутність таблиці products */
fun RemoteProductDto.toEntity(categoryId: Long) = ProductEntity(
    categoryId = categoryId,
    name = title,
    price = price,
    quantity = stock,
    remoteId = id
)

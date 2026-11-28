package com.boiko.shopapp.db

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * ЛР4. Таблиця 1 (батьківська): категорії товарів.
 * Назва категорії унікальна (унікальний індекс).
 */
@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

/**
 * ЛР4. Таблиця 2 (дочірня): товари на складі.
 * categoryId — зовнішній ключ на categories.id з правилами:
 *  - ON DELETE RESTRICT — не можна видалити категорію, у якій є товари;
 *  - ON UPDATE CASCADE  — зміна id категорії оновлює посилання в товарах.
 * remoteId — зовнішній ідентифікатор товару (null для товарів, доданих вручну).
 */
@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryId")]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val name: String,
    val price: Double,
    val quantity: Int,
    val remoteId: Int? = null
)

/** Результат JOIN-запиту: товар разом з назвою його категорії */
data class ProductWithCategory(
    val id: Long,
    val categoryId: Long,
    val name: String,
    val price: Double,
    val quantity: Int,
    val remoteId: Int?,
    val categoryName: String
) {
    fun toEntity() = ProductEntity(id, categoryId, name, price, quantity, remoteId)
}

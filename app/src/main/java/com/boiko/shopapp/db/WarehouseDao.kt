package com.boiko.shopapp.db

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

/** ЛР4. DAO складу: читання через Flow, запис — suspend-функції */
@Dao
interface WarehouseDao {

    // ---------- Категорії ----------
    @Query("SELECT * FROM categories ORDER BY name")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    suspend fun findCategoryByName(name: String): CategoryEntity?

    @Insert
    suspend fun insertCategory(category: CategoryEntity): Long

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    // ---------- Товари ----------
    /** JOIN двох таблиць по зовнішньому ключу */
    @Query(
        """
        SELECT p.id, p.categoryId, p.name, p.price, p.quantity, p.remoteId,
               c.name AS categoryName
        FROM products AS p
        INNER JOIN categories AS c ON c.id = p.categoryId
        ORDER BY p.name
        """
    )
    fun observeProducts(): Flow<List<ProductWithCategory>>

    @Insert
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert
    suspend fun insertProducts(products: List<ProductEntity>)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    /** ЛР5: видалення раніше імпортованих з API товарів перед новим імпортом */
    @Query("DELETE FROM products WHERE remoteId IS NOT NULL")
    suspend fun deleteImportedProducts()
}

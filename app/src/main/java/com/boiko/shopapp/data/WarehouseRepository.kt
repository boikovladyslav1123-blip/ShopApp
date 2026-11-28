package com.boiko.shopapp.data

import com.boiko.shopapp.db.CategoryEntity
import com.boiko.shopapp.db.ProductEntity
import com.boiko.shopapp.db.ProductWithCategory
import com.boiko.shopapp.db.WarehouseDao
import kotlinx.coroutines.flow.Flow

/** ЛР4. Репозиторій складу — прошарок між ViewModel і DAO */
class WarehouseRepository(private val dao: WarehouseDao) {
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val products: Flow<List<ProductWithCategory>> = dao.observeProducts()

    /** Початкові дані при першому запуску */
    suspend fun seedIfEmpty() {
        if (dao.countCategories() > 0) return
        val audio = dao.insertCategory(CategoryEntity(name = "Аудіо"))
        val accessories = dao.insertCategory(CategoryEntity(name = "Аксесуари"))
        dao.insertProduct(ProductEntity(categoryId = audio, name = "Навушники Sonic X", price = 1299.0, quantity = 12))
        dao.insertProduct(ProductEntity(categoryId = audio, name = "Колонка BoomBox Mini", price = 899.0, quantity = 0))
        dao.insertProduct(ProductEntity(categoryId = accessories, name = "Павербанк 20 000", price = 749.0, quantity = 25))
    }

    // ---------- Категорії ----------
    suspend fun addCategory(name: String) = dao.insertCategory(CategoryEntity(name = name))
    suspend fun renameCategory(category: CategoryEntity, name: String) =
        dao.updateCategory(category.copy(name = name))
    suspend fun deleteCategory(category: CategoryEntity) = dao.deleteCategory(category)

    // ---------- Товари ----------
    suspend fun addProduct(categoryId: Long, name: String, price: Double, quantity: Int) =
        dao.insertProduct(ProductEntity(categoryId = categoryId, name = name, price = price, quantity = quantity))
    suspend fun updateProduct(product: ProductEntity) = dao.updateProduct(product)
    suspend fun deleteProduct(product: ProductEntity) = dao.deleteProduct(product)
}

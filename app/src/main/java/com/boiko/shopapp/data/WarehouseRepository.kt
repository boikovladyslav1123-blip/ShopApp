package com.boiko.shopapp.data

import com.boiko.shopapp.db.CategoryEntity
import com.boiko.shopapp.db.ProductEntity
import com.boiko.shopapp.db.ProductWithCategory
import com.boiko.shopapp.db.WarehouseDao
import com.boiko.shopapp.network.DummyJsonApi
import com.boiko.shopapp.network.NetworkModule
import com.boiko.shopapp.network.toEntity
import kotlinx.coroutines.flow.Flow

/** ЛР4–5. Репозиторій складу: локальна БД (Room) + мережа (Retrofit) */
class WarehouseRepository(
    private val dao: WarehouseDao,
    private val api: DummyJsonApi = NetworkModule.api
) {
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

    // ---------- ЛР5: імпорт з API ----------
    /**
     * Завантажує товари з DummyJSON і зберігає їх у БД.
     * Категорії з API створюються, якщо їх ще немає; старі імпортовані товари
     * попередньо видаляються, тому повторний імпорт не створює дублікатів.
     */
    suspend fun importFromApi(limit: Int = 20): Int {
        val response = api.getProducts(limit)
        if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code()}")
        val remote = response.body()?.products.orEmpty()

        dao.deleteImportedProducts()
        val categoryIds = mutableMapOf<String, Long>()
        val entities = remote.map { dto ->
            val categoryId = categoryIds.getOrPut(dto.category) {
                dao.findCategoryByName(dto.category)?.id
                    ?: dao.insertCategory(CategoryEntity(name = dto.category))
            }
            dto.toEntity(categoryId)
        }
        dao.insertProducts(entities)
        return entities.size
    }
}

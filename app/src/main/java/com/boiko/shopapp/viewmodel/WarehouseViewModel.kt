package com.boiko.shopapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.boiko.shopapp.data.WarehouseRepository
import com.boiko.shopapp.db.CategoryEntity
import com.boiko.shopapp.db.ProductWithCategory
import com.boiko.shopapp.db.ShopDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Рядок спільного списку складу: категорія (таблиця 1) або товар (таблиця 2) */
sealed interface WarehouseRow {
    val key: String

    data class CategoryHeader(
        val category: CategoryEntity,
        val productCount: Int,
        val totalValue: Double
    ) : WarehouseRow {
        override val key: String get() = "category_${category.id}"
    }

    data class ProductRow(val product: ProductWithCategory) : WarehouseRow {
        override val key: String get() = "product_${product.id}"
    }
}

/** ЛР4–5. ViewModel складу: спільний список, операції з БД та імпорт з API */
class WarehouseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WarehouseRepository(ShopDatabase.getInstance(application).warehouseDao())

    /** Дві таблиці → один список: категорія, під нею її товари */
    val rows: StateFlow<List<WarehouseRow>> =
        combine(repository.categories, repository.products) { categories, products ->
            categories.flatMap { category ->
                val items = products.filter { it.categoryId == category.id }
                listOf(
                    WarehouseRow.CategoryHeader(
                        category = category,
                        productCount = items.size,
                        totalValue = items.sumOf { it.price * it.quantity }
                    )
                ) + items.map { WarehouseRow.ProductRow(it) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Повідомлення для користувача (помилки, результат імпорту) */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch { repository.seedIfEmpty() }
    }

    /** Виконує операцію з БД і перехоплює помилки (наприклад, порушення зовнішнього ключа) */
    private fun runDb(errorText: String, block: suspend () -> Unit) = viewModelScope.launch {
        try {
            block()
            _message.value = null
        } catch (e: Exception) {
            _message.value = errorText
        }
    }

    fun addCategory(name: String) =
        runDb("Категорія «$name» вже існує") { repository.addCategory(name) }

    fun renameCategory(category: CategoryEntity, name: String) =
        runDb("Категорія «$name» вже існує") { repository.renameCategory(category, name) }

    fun deleteCategory(category: CategoryEntity) =
        runDb("Не можна видалити «${category.name}»: у категорії є товари (ON DELETE RESTRICT)") {
            repository.deleteCategory(category)
        }

    fun addProduct(categoryId: Long, name: String, price: Double, quantity: Int) =
        runDb("Не вдалося додати товар") { repository.addProduct(categoryId, name, price, quantity) }

    fun editProduct(product: ProductWithCategory, name: String, price: Double, quantity: Int) =
        runDb("Не вдалося змінити товар") {
            repository.updateProduct(product.toEntity().copy(name = name, price = price, quantity = quantity))
        }

    fun changeQuantity(product: ProductWithCategory, delta: Int) =
        runDb("Не вдалося змінити кількість") {
            val newQty = (product.quantity + delta).coerceAtLeast(0)
            repository.updateProduct(product.toEntity().copy(quantity = newQty))
        }

    fun deleteProduct(product: ProductWithCategory) =
        runDb("Не вдалося видалити товар") { repository.deleteProduct(product.toEntity()) }

    /** ЛР5: завантаження товарів з API та збереження в БД */
    fun importFromApi() = viewModelScope.launch {
        _isLoading.value = true
        _message.value = try {
            "Імпортовано з DummyJSON: ${repository.importFromApi()} товарів"
        } catch (e: Exception) {
            "Помилка мережі: ${e.message ?: "немає з'єднання"}"
        }
        _isLoading.value = false
    }

    fun clearMessage() {
        _message.value = null
    }
}

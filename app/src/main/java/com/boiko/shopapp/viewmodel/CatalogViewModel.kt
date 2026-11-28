package com.boiko.shopapp.viewmodel

import androidx.lifecycle.ViewModel
import com.boiko.shopapp.data.ShopRepository
import com.boiko.shopapp.model.CatalogItem
import com.boiko.shopapp.model.Product

/** ЛР3. ViewModel каталогу: отримує дані з репозиторію та зберігає їх */
class CatalogViewModel(
    private val repository: ShopRepository = ShopRepository()
) : ViewModel() {

    val catalog: List<CatalogItem> = repository.getCatalog()
    val featuredProduct: Product = repository.getFeaturedProduct()

    fun findProduct(id: Int): Product? = repository.findProduct(id)
}

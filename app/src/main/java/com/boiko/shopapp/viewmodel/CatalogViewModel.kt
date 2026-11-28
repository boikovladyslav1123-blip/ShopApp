package com.boiko.shopapp.viewmodel

import androidx.lifecycle.ViewModel
import com.boiko.shopapp.data.ShopRepository
import com.boiko.shopapp.model.Product

/** ViewModel каталогу: «товар дня» і пошук товару за id */
class CatalogViewModel(
    private val repository: ShopRepository = ShopRepository()
) : ViewModel() {

    val featuredProduct: Product = repository.getFeaturedProduct()

    fun findProduct(id: Int): Product? = repository.findProduct(id)
}

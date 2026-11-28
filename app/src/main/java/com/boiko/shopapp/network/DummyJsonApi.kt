package com.boiko.shopapp.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** ЛР5. Опис запитів до API DummyJSON для Retrofit */
interface DummyJsonApi {

    /** GET https://dummyjson.com/products?limit=20&select=title,category,price,stock */
    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int,
        @Query("select") select: String = "title,category,price,stock"
    ): Response<ProductsResponseDto>
}

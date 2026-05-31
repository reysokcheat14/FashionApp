package com.fashion.app.data.remote

import com.fashion.app.data.remote.model.RemoteProduct
import retrofit2.http.GET
import retrofit2.http.Path

interface FakeStoreApi {
    @GET("products")
    suspend fun getProducts(): List<RemoteProduct>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): RemoteProduct

    @GET("products/categories")
    suspend fun getCategories(): List<String>

    @GET("products/category/{category}")
    suspend fun getProductsByCategory(@Path("category") category: String): List<RemoteProduct>

    companion object {
        const val BASE_URL = "https://fakestoreapi.com/"
    }
}

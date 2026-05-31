package com.fashion.app.data.repository

import com.fashion.app.data.model.Category
import com.fashion.app.data.model.Product
import com.fashion.app.data.model.Resource
import com.fashion.app.data.remote.FakeStoreApi
import com.fashion.app.data.remote.model.toProduct
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteProductRepository @Inject constructor(
    private val api: FakeStoreApi
) {
    suspend fun getProducts(): Resource<List<Product>> {
        return try {
            val remoteProducts = api.getProducts()
            Resource.Success(remoteProducts.map { it.toProduct() })
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unknown error occurred")
        }
    }

    suspend fun getProductById(id: String): Resource<Product> {
        return try {
            val remoteProduct = api.getProduct(id.toInt())
            Resource.Success(remoteProduct.toProduct())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unknown error occurred")
        }
    }

    suspend fun getCategories(): Resource<List<Category>> {
        return try {
            val strings = api.getCategories()
            Resource.Success(strings.map { name ->
                Category(id = name, name = name.replaceFirstChar { it.uppercase() })
            })
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unknown error occurred")
        }
    }

    suspend fun getProductsByCategory(category: String): Resource<List<Product>> {
        return try {
            val remoteProducts = api.getProductsByCategory(category.lowercase())
            Resource.Success(remoteProducts.map { it.toProduct() })
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unknown error occurred")
        }
    }
}

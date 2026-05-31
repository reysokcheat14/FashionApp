package com.fashion.app.data.remote.model

import com.fashion.app.data.model.Product
import com.google.gson.annotations.SerializedName

data class RemoteProduct(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String,
    val rating: RemoteRating?
)

data class RemoteRating(
    val rate: Double,
    val count: Int
)

fun RemoteProduct.toProduct(): Product {
    return Product(
        id = this.id.toString(),
        name = this.title,
        description = this.description,
        price = this.price,
        originalPrice = this.price, // API doesn't provide original price
        imageUrl = this.image,
        category = this.category,
        brand = "FakeStore",
        rating = this.rating?.rate ?: 0.0,
        reviewCount = this.rating?.count ?: 0
    )
}

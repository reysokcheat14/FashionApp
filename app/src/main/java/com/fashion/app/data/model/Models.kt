package com.fashion.app.data.model

import com.google.firebase.firestore.DocumentId

// ── User ──────────────────────────────────────────────────────────────────────
data class User(
    @DocumentId val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val avatarUrl: String = "",
    val address: Address = Address()
)

data class Address(
    val street: String = "",
    val city: String = "",
    val state: String = "",
    val zipCode: String = "",
    val country: String = "Cambodia"
)

// ── Product ───────────────────────────────────────────────────────────────────
data class Product(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val imageUrl: String = "",
    val images: List<String> = emptyList(),
    val category: String = "",
    val brand: String = "",
    val sizes: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val stock: Int = 0,
    val isNew: Boolean = false,
    val isFeatured: Boolean = false
) {
    val discountPercent: Int
        get() = if (originalPrice > 0 && originalPrice > price)
            ((1 - price / originalPrice) * 100).toInt() else 0
}

// ── Category ──────────────────────────────────────────────────────────────────
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val iconUrl: String = "",
    val color: String = ""
)

// ── Cart ──────────────────────────────────────────────────────────────────────
data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val price: Double = 0.0,
    val size: String = "",
    val color: String = "",
    val quantity: Int = 1
) {
    val subtotal: Double get() = price * quantity
}

// ── Wishlist ──────────────────────────────────────────────────────────────────
data class WishlistItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0
)

// ── Order ─────────────────────────────────────────────────────────────────────
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val items: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val shippingAddress: Address = Address(),
    val paymentMethod: String = "",
    val status: OrderStatus = OrderStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

enum class OrderStatus {
    PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
}

// ── Review ────────────────────────────────────────────────────────────────────
data class Review(
    @DocumentId val id: String = "",
    val productId: String = "",
    val userId: String = "",
    val userName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

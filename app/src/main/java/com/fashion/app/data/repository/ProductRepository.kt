package com.fashion.app.data.repository

import com.fashion.app.data.model.Category
import com.fashion.app.data.model.Product
import com.fashion.app.data.model.Resource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun getProducts(
        category: String? = null,
        searchQuery: String? = null,
        sortBy: String = "createdAt",
        limit: Long = 20
    ): Resource<List<Product>> {
        return try {
            var query: Query = firestore.collection("products")
            if (!category.isNullOrBlank()) {
                query = query.whereEqualTo("category", category)
            }
            val snapshot = query.get().await()
            var products = snapshot.toObjects(Product::class.java)

            if (!searchQuery.isNullOrBlank()) {
                val q = searchQuery.lowercase()
                products = products.filter {
                    it.name.lowercase().contains(q) ||
                    it.brand.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
                }
            }
            Resource.Success(products)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch products")
        }
    }

    suspend fun getProductById(id: String): Resource<Product> {
        return try {
            val doc = firestore.collection("products").document(id).get().await()
            val product = doc.toObject(Product::class.java) ?: return Resource.Error("Product not found")
            Resource.Success(product)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch product")
        }
    }

    suspend fun getFeaturedProducts(): Resource<List<Product>> {
        return try {
            val snapshot = firestore.collection("products")
                .whereEqualTo("isFeatured", true)
                .limit(10)
                .get().await()
            Resource.Success(snapshot.toObjects(Product::class.java))
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch featured products")
        }
    }

    suspend fun getCategories(): Resource<List<Category>> {
        return try {
            val snapshot = firestore.collection("categories").get().await()
            Resource.Success(snapshot.toObjects(Category::class.java))
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch categories")
        }
    }

    suspend fun seedDatabase(): Resource<Unit> {
        return try {
            val batch = firestore.batch()

            val categories = listOf(
                Category(id = "women",       name = "Women",       color = "#E63946"),
                Category(id = "men",         name = "Men",         color = "#1A1A2E"),
                Category(id = "kids",        name = "Kids",        color = "#F59E0B"),
                Category(id = "shoes",       name = "Shoes",       color = "#10B981"),
                Category(id = "accessories", name = "Accessories", color = "#8B5CF6"),
                Category(id = "beauty",      name = "Beauty",      color = "#EC4899")
            )
            categories.forEach { batch.set(firestore.collection("categories").document(it.id), it) }

            val products = listOf(
                Product(name = "Floral Summer Dress", description = "A beautiful floral print dress perfect for summer outings. Lightweight, breathable fabric with a flattering A-line silhouette.", price = 29.99, originalPrice = 49.99, imageUrl = "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=400", category = "Women", brand = "FASHION", sizes = listOf("XS", "S", "M", "L", "XL"), colors = listOf("Red", "Blue", "White"), rating = 4.5, reviewCount = 128, stock = 50, isNew = true, isFeatured = true),
                Product(name = "Classic White Shirt", description = "Timeless white button-down shirt made from 100% premium cotton. Perfect for both casual and formal occasions.", price = 24.99, originalPrice = 35.00, imageUrl = "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=400", category = "Men", brand = "FASHION", sizes = listOf("S", "M", "L", "XL", "XXL"), colors = listOf("White", "Light Blue"), rating = 4.7, reviewCount = 95, stock = 80, isNew = false, isFeatured = true),
                Product(name = "Slim Fit Jeans", description = "Modern slim fit jeans with a comfortable stretch fabric. Versatile style that works from day to night.", price = 39.99, originalPrice = 55.00, imageUrl = "https://images.unsplash.com/photo-1542272454315-4c01d7abdf4a?w=400", category = "Men", brand = "FASHION", sizes = listOf("28", "30", "32", "34", "36"), colors = listOf("Dark Blue", "Black", "Grey"), rating = 4.4, reviewCount = 213, stock = 65, isNew = false, isFeatured = false),
                Product(name = "Sneaker Runner Pro", description = "High-performance running sneakers with cushioned sole and breathable mesh upper. Great for sport and casual wear.", price = 59.99, originalPrice = 89.99, imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400", category = "Shoes", brand = "FASHION", sizes = listOf("36", "37", "38", "39", "40", "41", "42", "43", "44"), colors = listOf("White", "Black", "Red"), rating = 4.8, reviewCount = 342, stock = 40, isNew = true, isFeatured = true),
                Product(name = "Kids Cartoon Tee", description = "Fun and colorful cartoon printed t-shirt for kids. Made from soft, skin-friendly cotton.", price = 12.99, originalPrice = 18.00, imageUrl = "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?w=400", category = "Kids", brand = "FASHION", sizes = listOf("2Y", "4Y", "6Y", "8Y", "10Y"), colors = listOf("Yellow", "Pink", "Blue"), rating = 4.6, reviewCount = 77, stock = 100, isNew = false, isFeatured = false),
                Product(name = "Leather Handbag", description = "Elegant faux leather handbag with multiple compartments. Perfect for work or going out.", price = 44.99, originalPrice = 70.00, imageUrl = "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=400", category = "Accessories", brand = "FASHION", sizes = listOf("One Size"), colors = listOf("Brown", "Black", "Beige"), rating = 4.3, reviewCount = 156, stock = 30, isNew = true, isFeatured = true),
                Product(name = "Moisturizing Face Cream", description = "Hydrating daily face cream with natural ingredients. Suitable for all skin types.", price = 18.99, originalPrice = 25.00, imageUrl = "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=400", category = "Beauty", brand = "FASHION", sizes = listOf("50ml", "100ml"), colors = emptyList(), rating = 4.9, reviewCount = 430, stock = 200, isNew = false, isFeatured = false),
                Product(name = "Floral Maxi Skirt", description = "Flowing maxi skirt with a vibrant floral pattern. Elastic waistband for comfort.", price = 22.99, originalPrice = 32.00, imageUrl = "https://images.unsplash.com/photo-1583496661160-fb5218afa9a8?w=400", category = "Women", brand = "FASHION", sizes = listOf("XS", "S", "M", "L"), colors = listOf("Floral Pink", "Floral Blue"), rating = 4.2, reviewCount = 88, stock = 45, isNew = false, isFeatured = false)
            )
            products.forEach { batch.set(firestore.collection("products").document(), it) }
            batch.commit().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Seeding failed")
        }
    }
}

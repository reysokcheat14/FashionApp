package com.fashion.app.data.repository

import com.fashion.app.data.model.CartItem
import com.fashion.app.data.model.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private fun cartRef() = firestore
        .collection("users")
        .document(auth.currentUser?.uid ?: "guest")
        .collection("cart")

    fun getCartItems(): Flow<List<CartItem>> = callbackFlow {
        val listener = cartRef().addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            val items = snapshot?.toObjects(CartItem::class.java) ?: emptyList()
            trySend(items)
        }
        awaitClose { listener.remove() }
    }

    suspend fun addToCart(item: CartItem): Resource<Unit> {
        return try {
            // Check if same product+size+color already in cart
            val existing = cartRef()
                .whereEqualTo("productId", item.productId)
                .whereEqualTo("size", item.size)
                .whereEqualTo("color", item.color)
                .get().await()

            if (!existing.isEmpty) {
                val doc = existing.documents[0]
                val current = doc.toObject(CartItem::class.java)!!
                cartRef().document(doc.id)
                    .update("quantity", current.quantity + item.quantity).await()
            } else {
                cartRef().add(item).await()
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to add to cart")
        }
    }

    suspend fun updateQuantity(itemId: String, quantity: Int): Resource<Unit> {
        return try {
            if (quantity <= 0) {
                cartRef().document(itemId).delete().await()
            } else {
                cartRef().document(itemId).update("quantity", quantity).await()
            }
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update quantity")
        }
    }

    suspend fun removeFromCart(itemId: String): Resource<Unit> {
        return try {
            cartRef().document(itemId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to remove item")
        }
    }

    suspend fun clearCart(): Resource<Unit> {
        return try {
            val batch = firestore.batch()
            val items = cartRef().get().await()
            items.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to clear cart")
        }
    }
}

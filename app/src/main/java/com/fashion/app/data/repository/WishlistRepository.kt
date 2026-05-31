package com.fashion.app.data.repository

import com.fashion.app.data.model.Resource
import com.fashion.app.data.model.WishlistItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WishlistRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private fun wishlistRef() = firestore
        .collection("users")
        .document(auth.currentUser?.uid ?: "guest")
        .collection("wishlist")

    fun getWishlistItems(): Flow<List<WishlistItem>> = callbackFlow {
        val listener = wishlistRef().addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            trySend(snapshot?.toObjects(WishlistItem::class.java) ?: emptyList())
        }
        awaitClose { listener.remove() }
    }

    suspend fun addToWishlist(item: WishlistItem): Resource<Unit> {
        return try {
            wishlistRef().document(item.productId).set(item).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to add to wishlist")
        }
    }

    suspend fun removeFromWishlist(productId: String): Resource<Unit> {
        return try {
            wishlistRef().document(productId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to remove from wishlist")
        }
    }

    suspend fun isInWishlist(productId: String): Boolean {
        return try {
            val doc = wishlistRef().document(productId).get().await()
            doc.exists()
        } catch (e: Exception) {
            false
        }
    }
}

package com.fashion.app.data.repository

import com.fashion.app.data.model.Order
import com.fashion.app.data.model.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    suspend fun placeOrder(order: Order): Resource<String> {
        return try {
            val uid = auth.currentUser?.uid ?: return Resource.Error("Not logged in")
            val docRef = firestore.collection("orders").add(order.copy(userId = uid)).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to place order")
        }
    }

    suspend fun getMyOrders(): Resource<List<Order>> {
        return try {
            val uid = auth.currentUser?.uid ?: return Resource.Error("Not logged in")
            val snapshot = firestore.collection("orders")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await()
            Resource.Success(snapshot.toObjects(Order::class.java))
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch orders")
        }
    }

    suspend fun getOrderById(orderId: String): Resource<Order> {
        return try {
            val doc = firestore.collection("orders").document(orderId).get().await()
            val order = doc.toObject(Order::class.java) ?: return Resource.Error("Order not found")
            Resource.Success(order)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch order")
        }
    }
}

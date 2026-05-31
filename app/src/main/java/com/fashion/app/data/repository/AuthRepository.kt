package com.fashion.app.data.repository

import android.util.Log
import com.fashion.app.data.model.Resource
import com.fashion.app.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val TAG = "AuthRepository"

    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn: Boolean get() = auth.currentUser != null

    suspend fun login(email: String, password: String): Resource<FirebaseUser> {
        return try {
            Log.d(TAG, "Attempting login for: $email")
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Log.d(TAG, "Login successful for UID: ${result.user?.uid}")
            Resource.Success(result.user!!)
        } catch (e: Exception) {
            Log.e(TAG, "Login failed: ${e.message}")
            Resource.Error(e.message ?: "Login failed")
        }
    }

    suspend fun register(name: String, email: String, password: String): Resource<FirebaseUser> {
        return try {
            Log.d(TAG, "Attempting registration for: $email")
            // 1. Create User in Firebase Authentication
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!
            val uid = firebaseUser.uid
            Log.d(TAG, "Auth user created with UID: $uid")

            // 2. Create User Profile in Firestore
            val user = User(uid = uid, name = name, email = email)
            firestore.collection("users").document(uid).set(user).await()
            Log.d(TAG, "Firestore user profile created for: $email")

            Resource.Success(firebaseUser)
        } catch (e: Exception) {
            Log.e(TAG, "Registration failed: ${e.message}")
            Resource.Error(e.message ?: "Registration failed")
        }
    }

    suspend fun getProfile(): Resource<User> {
        return try {
            val firebaseUser = auth.currentUser ?: return Resource.Error("Not logged in")
            val uid = firebaseUser.uid
            val doc = firestore.collection("users").document(uid).get().await()
            
            val user = if (doc.exists()) {
                doc.toObject(User::class.java)!!
            } else {
                // Fallback to Firebase Auth data if Firestore profile doesn't exist
                Log.w(TAG, "Firestore profile not found, falling back to Auth data.")
                User(uid = uid, name = firebaseUser.displayName ?: "User", email = firebaseUser.email ?: "")
            }
            
            Log.d(TAG, "Profile fetched for: ${user.email}")
            Resource.Success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Fetch profile failed: ${e.message}")
            Resource.Error(e.message ?: "Failed to fetch profile")
        }
    }

    suspend fun updateProfile(user: User): Resource<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: return Resource.Error("Not logged in")
            firestore.collection("users").document(uid).set(user).await()
            Log.d(TAG, "Profile updated for UID: $uid")
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Update profile failed: ${e.message}")
            Resource.Error(e.message ?: "Failed to update profile")
        }
    }

    fun logout() {
        Log.d(TAG, "User logged out")
        auth.signOut()
    }
}

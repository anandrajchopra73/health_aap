package com.healthora.app.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            // Handle specific network errors
            val errorMessage = when {
                e.message?.contains("network", ignoreCase = true) == true -> 
                    "Network error. Please check your internet connection and try again."
                e.message?.contains("timeout", ignoreCase = true) == true -> 
                    "Connection timeout. Please check your internet connection and try again."
                e.message?.contains("recaptcha", ignoreCase = true) == true -> 
                    "Verification failed. Please try again in a few moments."
                e.message?.contains("email", ignoreCase = true) == true -> 
                    "Invalid email address. Please check and try again."
                e.message?.contains("password", ignoreCase = true) == true -> 
                    "Password is too weak. Please use a stronger password."
                else -> 
                    "Registration failed: ${e.message ?: "Unknown error"}"
            }
            Result.failure(Exception(errorMessage))
        }
    }

    suspend fun signOut() {
        auth.signOut()
    }

    suspend fun resetPassword(email: String): Result<Void> {
        return try {
            val result = auth.sendPasswordResetEmail(email).await()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

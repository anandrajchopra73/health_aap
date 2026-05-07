package com.healthora.app.utils

import android.util.Log
import com.healthora.app.model.UserProfile
import com.healthora.app.model.VitalRecord
import com.healthora.app.repository.FirebaseAuthRepository
import com.healthora.app.repository.FirebaseDatabaseRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

class FirebaseTestHelper {
    
    companion object {
        private const val TAG = "FirebaseTest"
        
        fun testFirebaseConnection() {
            Log.d(TAG, "Testing Firebase connection...")
            
            // Test Firebase Auth
            try {
                val auth = FirebaseAuth.getInstance()
                Log.d(TAG, "Firebase Auth initialized: ${auth.app.name}")
            } catch (e: Exception) {
                Log.e(TAG, "Firebase Auth initialization failed", e)
            }
            
            // Test Firestore
            try {
                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                Log.d(TAG, "Firestore initialized: ${db.app.name}")
            } catch (e: Exception) {
                Log.e(TAG, "Firestore initialization failed", e)
            }
        }
        
        fun testWriteReadOperations() {
            val authRepo = FirebaseAuthRepository()
            val dbRepo = FirebaseDatabaseRepository()
            
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Test user registration
                    val testEmail = "test${System.currentTimeMillis()}@example.com"
                    val testPassword = "test123456"
                    
                    Log.d(TAG, "Testing user registration with email: $testEmail")
                    val authResult = authRepo.signUp(testEmail, testPassword)
                    
                    authResult.fold(
                        onSuccess = { user ->
                            Log.d(TAG, "✅ User registration successful: ${user.uid}")
                            
                            // Test profile save
                            val testProfile = UserProfile(
                                name = "Test User",
                                age = "30",
                                gender = "Male",
                                weightKg = "70",
                                diseaseType = "Diabetes",
                                medicalHistory = "Test history",
                                currentSymptoms = "Test symptoms",
                                createdAt = Date(),
                                updatedAt = Date()
                            )
                            
                            val profileResult = dbRepo.saveUserProfile(testProfile)
                            profileResult.fold(
                                onSuccess = { 
                                    Log.d(TAG, "✅ Profile saved successfully")
                                    
                                    // Test vital record save
                                    val testVital = VitalRecord(
                                        date = "2024-01-01",
                                        sugarMgDl = 120,
                                        bpSystolic = 120,
                                        bpDiastolic = 80,
                                        heartRateBpm = 72,
                                        timestamp = Date()
                                    )
                                    
                                    val vitalResult = dbRepo.saveVitalRecord(testVital)
                                    vitalResult.fold(
                                        onSuccess = { Log.d(TAG, "✅ Vital record saved successfully") },
                                        onFailure = { error -> Log.e(TAG, "❌ Vital record save failed", error) }
                                    )
                                },
                                onFailure = { error -> Log.e(TAG, "❌ Profile save failed", error) }
                            )
                        },
                        onFailure = { error -> Log.e(TAG, "❌ User registration failed", error) }
                    )
                    
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Test operation failed", e)
                }
            }
        }
        
        fun testRealtimeListeners() {
            val dbRepo = FirebaseDatabaseRepository()
            
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    Log.d(TAG, "Testing real-time listeners...")
                    
                    // Test profile listener
                    dbRepo.getUserProfile().collect { profile ->
                        withContext(Dispatchers.Main) {
                            Log.d(TAG, "📱 Profile update received: ${profile?.name}")
                        }
                    }
                    
                    // Test vital records listener
                    dbRepo.getVitalRecords().collect { records ->
                        withContext(Dispatchers.Main) {
                            Log.d(TAG, "💓 Vital records update received: ${records.size} records")
                        }
                    }
                    
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Real-time listener test failed", e)
                }
            }
        }
        
        fun cleanupTestData() {
            val authRepo = FirebaseAuthRepository()
            
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    authRepo.signOut()
                    Log.d(TAG, "✅ Test user signed out")
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Cleanup failed", e)
                }
            }
        }
    }
}

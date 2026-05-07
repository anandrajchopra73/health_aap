package com.healthora.app.repository

import com.healthora.app.model.Medicine
import com.healthora.app.model.SymptomLog
import com.healthora.app.model.UserProfile
import com.healthora.app.model.VitalRecord
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

class FirebaseDatabaseRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getCurrentUserId(): String? = auth.currentUser?.uid

    // User Profile Operations
    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            // Save to users collection
            firestore.collection("users").document(userId).set(profile).await()
            println("✅ Profile saved to users collection for user: $userId")
            
            // Also save to patients collection so doctors can see them
            val patientData = mapOf(
                "id" to userId,
                "name" to profile.name,
                "email" to (auth.currentUser?.email ?: ""),
                "age" to profile.age,
                "gender" to profile.gender,
                "disease" to profile.diseaseType,
                "weightKg" to profile.weightKg,
                "medicalHistory" to profile.medicalHistory,
                "currentSymptoms" to profile.currentSymptoms,
                "riskLevel" to "medium", // Default risk level
                "createdAt" to System.currentTimeMillis(),
                "updatedAt" to System.currentTimeMillis()
            )
            firestore.collection("patients").document(userId).set(patientData).await()
            println("✅ Patient saved to patients collection: ${patientData}")
            
            Result.success(Unit)
        } catch (e: Exception) {
            println("❌ Error saving profile/patient: ${e.message}")
            Result.failure(e)
        }
    }
    
    // Save patient to collection (for existing users)
    suspend fun savePatientToCollection(userId: String, patientData: Map<String, Any>): Result<Unit> {
        return try {
            firestore.collection("patients").document(userId).set(patientData).await()
            println("✅ Existing user saved to patients collection: $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            println("❌ Error saving existing user to patients: ${e.message}")
            Result.failure(e)
        }
    }

    fun getUserProfile(): Flow<UserProfile?> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(null)
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = firestore.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(UserProfile::class.java))
            }
        awaitClose { listener.remove() }
    }

    // Vital Records Operations
    suspend fun saveVitalRecord(vitalRecord: VitalRecord): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            firestore.collection("users").document(userId)
                .collection("vitalRecords").add(vitalRecord).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getVitalRecords(): Flow<List<VitalRecord>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = firestore.collection("users").document(userId)
            .collection("vitalRecords")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val records = snapshot?.documents?.mapNotNull { 
                    it.toObject(VitalRecord::class.java)
                } ?: emptyList()
                trySend(records)
            }
        awaitClose { listener.remove() }
    }

    // Symptom Logs Operations
    suspend fun saveSymptomLog(symptomLog: SymptomLog): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            firestore.collection("users").document(userId)
                .collection("symptomLogs").add(symptomLog).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getSymptomLogs(): Flow<List<SymptomLog>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = firestore.collection("users").document(userId)
            .collection("symptomLogs")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val logs = snapshot?.documents?.mapNotNull { 
                    it.toObject(SymptomLog::class.java)
                } ?: emptyList()
                trySend(logs)
            }
        awaitClose { listener.remove() }
    }

    // Medicine Operations
    suspend fun saveMedicine(medicine: Medicine): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            firestore.collection("users").document(userId)
                .collection("medicines").add(medicine).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getMedicines(): Flow<List<Medicine>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = firestore.collection("users").document(userId)
            .collection("medicines")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val medicines = snapshot?.documents?.mapNotNull { 
                    it.toObject(Medicine::class.java)
                } ?: emptyList()
                trySend(medicines)
            }
        awaitClose { listener.remove() }
    }
}

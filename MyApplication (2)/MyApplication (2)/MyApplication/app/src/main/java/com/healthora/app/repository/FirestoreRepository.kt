package com.healthora.app.repository

import com.healthora.app.model.DoctorMessage
import com.healthora.app.model.PatientDoctorShare
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Firestore repository for doctor-patient communication.
 * This connects the Android patient app with the Doctor Panel web dashboard.
 */
class FirestoreRepository {
    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }
    private val auth = FirebaseAuth.getInstance()

    private fun getCurrentUserId(): String? = auth.currentUser?.uid
    private fun getDoctorsCollection() = firestore.collection("doctors")
    private fun getPatientsCollection() = firestore.collection("patients")
    private fun getMessagesCollection() = firestore.collection("messages")
    private fun getAlertsCollection() = firestore.collection("alerts")
    private fun getSharesCollection() = firestore.collection("patientDoctorShares")

    // ==================== PATIENT-DOCTOR MESSAGES ====================
    
    suspend fun sendMessageToDoctor(doctorId: String, message: String): Result<String> {
        val patientId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val messageData = DoctorMessage(
                id = "", // Firestore will generate ID
                patientId = patientId,
                doctorId = doctorId,
                senderId = patientId,
                receiverId = doctorId,
                text = message,
                timestamp = System.currentTimeMillis(),
                read = false,
                type = "TEXT",
                patientName = "Current Patient" // This should come from user profile
            )
            val docRef = getMessagesCollection().document()
            docRef.set(messageData).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getMessagesWithDoctor(doctorId: String): Flow<List<DoctorMessage>> = callbackFlow {
        val patientId = getCurrentUserId()
        if (patientId == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = getMessagesCollection()
            .whereEqualTo("patientId", patientId)
            .whereEqualTo("doctorId", doctorId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(Exception(error.message))
                    return@addSnapshotListener
                }
                
                val messages = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject<DoctorMessage>()?.copy(id = doc.id)
                }?.sortedBy { it.timestamp } ?: emptyList()
                
                trySend(messages)
            }

        awaitClose { listener.remove() }
    }

    // ==================== PATIENT PROFILE FOR DOCTORS ====================
    
    suspend fun sharePatientDataWithDoctor(doctorId: String): Result<Unit> {
        val patientId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val shareData = PatientDoctorShare(
                patientId = patientId,
                doctorId = doctorId,
                sharedAt = System.currentTimeMillis(),
                active = true
            )
            getSharesCollection().document("$patientId-$doctorId").set(shareData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun revokePatientDataSharing(doctorId: String): Result<Unit> {
        val patientId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val updates = mapOf(
                "active" to false,
                "revokedAt" to System.currentTimeMillis()
            )
            getSharesCollection().document("$patientId-$doctorId").update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== ALERTS FROM DOCTORS ====================
    
    fun getDoctorAlerts(): Flow<List<FirestoreDoctorAlert>> = callbackFlow {
        val patientId = getCurrentUserId()
        if (patientId == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = getAlertsCollection()
            .whereEqualTo("patientId", patientId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(Exception(error.message))
                    return@addSnapshotListener
                }
                
                val alerts = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject<FirestoreDoctorAlert>()?.copy(id = doc.id)
                }?.sortedByDescending { it.timestamp } ?: emptyList()
                
                trySend(alerts)
            }

        awaitClose { listener.remove() }
    }

    suspend fun markAlertAsRead(alertId: String): Result<Unit> {
        val patientId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            getAlertsCollection().document(alertId).update("read", true).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== CONNECTED DOCTORS ====================
    
    fun getAllDoctors(): Flow<List<FirestoreDoctorProfile>> = callbackFlow {
        val listener = getDoctorsCollection()
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(Exception(error.message))
                    return@addSnapshotListener
                }
                
                val doctors = snapshot?.documents?.mapNotNull { doc ->
                    val doctor = doc.toObject<FirestoreDoctorProfile>()
                    doctor?.copy(uid = doc.id)
                } ?: emptyList()
                
                trySend(doctors)
            }

        awaitClose { listener.remove() }
    }
    
    fun getConnectedDoctors(): Flow<List<FirestoreConnectedDoctor>> = callbackFlow {
        val patientId = getCurrentUserId()
        if (patientId == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = getSharesCollection()
            .whereEqualTo("patientId", patientId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(Exception(error.message))
                    return@addSnapshotListener
                }
                
                val connections = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject<FirestoreConnectedDoctor>()
                }?.filter { it.active } ?: emptyList()
                
                trySend(connections)
            }

        awaitClose { listener.remove() }
    }
}

@IgnoreExtraProperties
data class FirestoreDoctorAlert(
    val id: String = "",
    val message: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val timestamp: Long = 0,
    val read: Boolean = false,
    val type: String = "connection_request"
) {
    constructor() : this("", "", "", "", 0, false, "connection_request")
}

@IgnoreExtraProperties
data class FirestoreConnectedDoctor(
    val doctorId: String = "",
    val doctorName: String = "",
    val specialty: String = "",
    val patientId: String = "",
    val sharedAt: Long = 0,
    val active: Boolean = false
) {
    constructor() : this("", "", "", "", 0, false)
}

@IgnoreExtraProperties
data class FirestoreDoctorProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val specialization: String = "",
    val yearsOfExperience: String = "",
    val isAvailable: Boolean = true,
    val rating: Double = 0.0,
    val consultationFee: String = ""
)

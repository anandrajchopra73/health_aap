package com.healthora.app.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// Data classes for Realtime Database
data class DoctorProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val specialization: String = "",
    val yearsOfExperience: String = "",
    val isAvailable: Boolean = true,
    val rating: Double = 0.0,
    val consultationFee: String = ""
)

data class ConnectedDoctor(
    val id: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val specialty: String = "",
    val patientId: String = "",
    val connectedAt: Long = 0,
    val sharedAt: Long = 0,
    val active: Boolean = false,
    val status: String = "pending",
    val lastMessage: String = "",
    val lastMessageTime: Long = 0,
    val dataSharingEnabled: Boolean = false
)

data class DoctorAlert(
    val id: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val message: String = "",
    val timestamp: Long = 0,
    val read: Boolean = false,
    val type: String = "connection_request"
)

class DoctorPatientRepository {
    private val database: FirebaseDatabase by lazy { FirebaseDatabase.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth = FirebaseAuth.getInstance()

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    private fun getConnectionsRef() = database.getReference("doctorPatientConnections")
    private fun getAlertsRef() = database.getReference("doctorAlerts")
    private fun getDoctorsCollection() = firestore.collection("doctors")

    // Doctors are registered by the web dashboard in Firestore under doctors/{uid}.
    fun getAllDoctors(): Flow<List<DoctorProfile>> = callbackFlow {
        // Fetch doctors from Firestore (public data - no authentication required)
        val listener = getDoctorsCollection().addSnapshotListener { snapshot, error ->
            if (error != null) {
                println("DEBUG: Firestore error in getAllDoctors: ${error.message}")
                close(Exception(error.message))
                return@addSnapshotListener
            }

            println("DEBUG: Firestore snapshot received, documents count: ${snapshot?.documents?.size ?: 0}")
            
            val doctors = snapshot?.documents?.map { doc ->
                println("DEBUG: Processing doctor document: ${doc.id}, data: ${doc.data}")
                DoctorProfile(
                    uid = doc.id,
                    fullName = doc.getString("fullName").orEmpty(),
                    email = doc.getString("email").orEmpty(),
                    specialization = doc.getString("specialization").orEmpty(),
                    yearsOfExperience = when (val value = doc.get("yearsOfExperience")) {
                        is Number -> value.toInt().toString()
                        is String -> value
                        else -> ""
                    },
                    isAvailable = doc.getBoolean("isAvailable") ?: true,
                    rating = (doc.getDouble("rating") ?: 0.0),
                    consultationFee = when (val value = doc.get("consultationFee")) {
                        is Number -> value.toString()
                        is String -> value
                        else -> ""
                    }
                )
            }?.filter { it.fullName.isNotBlank() } ?: emptyList()
            
            println("DEBUG: Final doctors list size: ${doctors.size}")
            trySend(doctors)
        }

        awaitClose { listener.remove() }
    }

    // Get doctors connected to current user
    fun getConnectedDoctors(): Flow<List<ConnectedDoctor>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = getConnectionsRef()
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    // Get all connections and filter manually
                    val allConnections = snapshot.children.mapNotNull {
                        it.getValue(ConnectedDoctor::class.java)
                    }
                    
                    // Filter for current user's connections
                    val connections = allConnections.filter { it.patientId == userId }
                    trySend(connections)
                }

                override fun onCancelled(error: DatabaseError) {
                    close(Exception(error.message))
                }
            })

        awaitClose { getConnectionsRef().removeEventListener(listener) }
    }

    // Get doctor alerts for current user
    fun getDoctorAlerts(): Flow<List<DoctorAlert>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = getAlertsRef()
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    // Get all alerts and filter manually for current user
                    val allAlerts = snapshot.children.mapNotNull {
                        it.getValue(DoctorAlert::class.java)
                    }
                    
                    // Filter for current user's alerts
                    val alerts = allAlerts.filter { it.patientId == userId }
                        .sortedByDescending { it.timestamp }
                    trySend(alerts)
                }

                override fun onCancelled(error: DatabaseError) {
                    close(Exception(error.message))
                }
            })

        awaitClose { getAlertsRef().removeEventListener(listener) }
    }

    // Send message to doctor (creates connection if not exists)
    suspend fun sendMessageToDoctor(doctorId: String, message: String): Result<String> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        
        return try {
            // First, save the message to Firestore for cross-platform visibility
            val chatMessage = com.healthora.app.model.ChatMessage(
                id = "",
                text = message,
                isUser = true,
                category = "DOCTOR_CHAT",
                doctorId = doctorId,
                patientId = userId,
                senderId = userId,
                receiverId = doctorId,
                senderType = "patient",
                read = false,
                type = "TEXT"
            )
            
            val messageResult = RealtimeDatabaseRepository().saveChatMessage(chatMessage)
            if (messageResult.isFailure) {
                return Result.failure(messageResult.exceptionOrNull() ?: Exception("Failed to save message"))
            }
            
            // Check if connection already exists using a different approach
            val connectionsSnapshot = getConnectionsRef()
                .get().await()
            
            var connectionExists = false
            var connectionId = ""
            
            // Manually search through connections to find existing one
            for (child in connectionsSnapshot.children) {
                val connection = child.getValue(ConnectedDoctor::class.java)
                if (connection != null && connection.patientId == userId && connection.doctorId == doctorId) {
                    connectionExists = true
                    connectionId = connection.id
                    break
                }
            }
            
            // Create connection if it doesn't exist
            if (!connectionExists) {
                connectionId = getConnectionsRef().push().key ?: ""
                val connection = ConnectedDoctor(
                    id = connectionId,
                    doctorId = doctorId,
                    patientId = userId,
                    connectedAt = System.currentTimeMillis(),
                    status = "pending",
                    lastMessage = message,
                    lastMessageTime = System.currentTimeMillis()
                )
                getConnectionsRef().child(connectionId).setValue(connection).await()
            } else {
                // Update last message
                getConnectionsRef().child(connectionId).child("lastMessage").setValue(message).await()
                getConnectionsRef().child(connectionId).child("lastMessageTime").setValue(System.currentTimeMillis()).await()
            }
            
            // Create alert for doctor
            val alertId = getAlertsRef().push().key ?: ""
            val alert = DoctorAlert(
                id = alertId,
                doctorId = doctorId,
                patientId = userId,
                message = message,
                timestamp = System.currentTimeMillis(),
                read = false,
                type = if (connectionExists) "message" else "connection_request"
            )
            getAlertsRef().child(alertId).setValue(alert).await()
            
            Result.success(connectionId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Share patient data with doctor
    suspend fun sharePatientDataWithDoctor(doctorId: String): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        
        return try {
            // Get all connections and find the specific one
            val connectionsSnapshot = getConnectionsRef()
                .get().await()
            
            for (child in connectionsSnapshot.children) {
                val connection = child.getValue(ConnectedDoctor::class.java)
                if (connection != null && connection.doctorId == doctorId && connection.patientId == userId) {
                    getConnectionsRef().child(connection.id).child("dataSharingEnabled").setValue(true).await()
                    break
                }
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Revoke data sharing
    suspend fun revokePatientDataSharing(doctorId: String): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        
        return try {
            // Get all connections and find the specific one manually
            val connectionsSnapshot = getConnectionsRef()
                .get().await()
            
            for (child in connectionsSnapshot.children) {
                val connection = child.getValue(ConnectedDoctor::class.java)
                if (connection != null && connection.doctorId == doctorId && connection.patientId == userId) {
                    getConnectionsRef().child(connection.id).child("dataSharingEnabled").setValue(false).await()
                    break
                }
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Mark alert as read
    suspend fun markAlertAsRead(alertId: String): Result<Unit> {
        return try {
            getAlertsRef().child(alertId).child("read").setValue(true).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

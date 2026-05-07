package com.healthora.app.repository

import com.healthora.app.model.ChatMessage
import com.healthora.app.model.CommunityPost
import com.healthora.app.model.CommunityReply
import com.healthora.app.model.FoodLog
import com.healthora.app.model.Medicine
import com.healthora.app.model.PartnerAlert
import com.healthora.app.model.PartnerConnection
import com.healthora.app.model.SymptomLog
import com.healthora.app.model.UserInsight
import com.healthora.app.model.VitalRecord
import com.healthora.app.model.WellnessActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class RealtimeDatabaseRepository {
    private val database: FirebaseDatabase by lazy { FirebaseDatabase.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth = FirebaseAuth.getInstance()

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    private fun getUserRef() = getCurrentUserId()?.let { database.getReference("users").child(it) }

    private fun getCommunityRef() = database.getReference("community")
    private fun getPartnersRef() = database.getReference("partners")
    private fun getMessagesRef() = database.getReference("messages")
    private fun getInsightsRef() = database.getReference("insights")
    private fun getWellnessRef() = database.getReference("wellness")
    private fun getFoodLogsRef() = database.getReference("foodLogs")

    // ==================== MEDICINE OPERATIONS ====================
    suspend fun saveMedicine(medicine: Medicine): Result<String> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val medicineId = userRef.child("medicines").push().key ?: ""
            val medicineWithId = medicine.copy(id = medicineId)
            userRef.child("medicines").child(medicineId).setValue(medicineWithId).await()
            Result.success(medicineId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMedicine(medicine: Medicine): Result<Unit> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            userRef.child("medicines").child(medicine.id).setValue(medicine).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMedicine(medicineId: String): Result<Unit> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            userRef.child("medicines").child(medicineId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getMedicines(): Flow<List<Medicine>> = callbackFlow {
        val userRef = getUserRef()
        if (userRef == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = userRef.child("medicines").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val medicines = snapshot.children.mapNotNull { 
                    it.getValue(Medicine::class.java) 
                }
                trySend(medicines)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        })

        awaitClose { userRef.child("medicines").removeEventListener(listener) }
    }

    // ==================== SYMPTOM LOG OPERATIONS ====================
    suspend fun saveSymptomLog(symptomLog: SymptomLog): Result<String> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val logId = userRef.child("symptomLogs").push().key ?: ""
            userRef.child("symptomLogs").child(logId).setValue(symptomLog).await()
            Result.success(logId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSymptomLog(logId: String, symptomLog: SymptomLog): Result<Unit> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            userRef.child("symptomLogs").child(logId).setValue(symptomLog).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSymptomLog(logId: String): Result<Unit> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            userRef.child("symptomLogs").child(logId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getSymptomLogs(): Flow<List<SymptomLog>> = callbackFlow {
        val userRef = getUserRef()
        if (userRef == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = userRef.child("symptomLogs").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val logs = snapshot.children.mapNotNull { 
                    it.getValue(SymptomLog::class.java) 
                }
                trySend(logs)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        })

        awaitClose { userRef.child("symptomLogs").removeEventListener(listener) }
    }

    // ==================== VITAL RECORDS (HEALTH DATA) OPERATIONS ====================
    suspend fun saveVitalRecord(vitalRecord: VitalRecord): Result<String> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val recordId = userRef.child("vitalRecords").push().key ?: ""
            userRef.child("vitalRecords").child(recordId).setValue(vitalRecord).await()
            Result.success(recordId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateVitalRecord(recordId: String, vitalRecord: VitalRecord): Result<Unit> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            userRef.child("vitalRecords").child(recordId).setValue(vitalRecord).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteVitalRecord(recordId: String): Result<Unit> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            userRef.child("vitalRecords").child(recordId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getVitalRecords(): Flow<List<VitalRecord>> = callbackFlow {
        val userRef = getUserRef()
        if (userRef == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = userRef.child("vitalRecords").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val records = snapshot.children.mapNotNull { 
                    it.getValue(VitalRecord::class.java) 
                }
                trySend(records)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        })

        awaitClose { userRef.child("vitalRecords").removeEventListener(listener) }
    }

    // ==================== DAILY HEALTH SUMMARY ====================
    suspend fun saveDailyHealthSummary(
        date: String,
        medicineCount: Int,
        symptomsLogged: Int,
        vitalRecordsCount: Int
    ): Result<Unit> {
        val userRef = getUserRef() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val summary = mapOf(
                "date" to date,
                "medicineCount" to medicineCount,
                "symptomsLogged" to symptomsLogged,
                "vitalRecordsCount" to vitalRecordsCount,
                "timestamp" to System.currentTimeMillis()
            )
            userRef.child("dailySummaries").child(date).setValue(summary).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getDailyHealthSummaries(): Flow<List<Map<String, Any>>> = callbackFlow {
        val userRef = getUserRef()
        if (userRef == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = userRef.child("dailySummaries").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val summaries = snapshot.children.mapNotNull { 
                    it.value as? Map<String, Any> 
                }
                trySend(summaries)
            }

            override fun onCancelled(error: DatabaseError) {
                close(Exception(error.message))
            }
        })

        awaitClose { userRef.child("dailySummaries").removeEventListener(listener) }
    }

    // ==================== COMMUNITY OPERATIONS ====================
    suspend fun saveCommunityPost(post: CommunityPost): Result<String> {
        return try {
            val postId = getCommunityRef().child("posts").push().key ?: ""
            val postWithId = post.copy(id = postId, userId = getCurrentUserId() ?: "")
            getCommunityRef().child("posts").child(postId).setValue(postWithId).await()
            Result.success(postId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun likeCommunityPost(postId: String): Result<Unit> {
        return try {
            val postRef = getCommunityRef().child("posts").child(postId)
            val snapshot = postRef.get().await()
            val currentLikes = snapshot.child("likes").getValue(Int::class.java) ?: 0
            postRef.child("likes").setValue(currentLikes + 1).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCommunityPosts(): Flow<List<CommunityPost>> = callbackFlow {
        val listener = getCommunityRef().child("posts")
            .orderByChild("timestamp")
            .limitToLast(100)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val posts = snapshot.children.mapNotNull {
                        it.getValue(CommunityPost::class.java)
                    }.reversed()
                    trySend(posts)
                }

                override fun onCancelled(error: DatabaseError) {
                    close(Exception(error.message))
                }
            })

        awaitClose { getCommunityRef().child("posts").removeEventListener(listener) }
    }

    suspend fun addReplyToPost(postId: String, reply: CommunityReply): Result<String> {
        return try {
            val replyId = getCommunityRef().child("posts").child(postId).child("replies").push().key ?: ""
            val replyWithId = reply.copy(id = replyId, postId = postId)
            getCommunityRef().child("posts").child(postId).child("replies").child(replyId).setValue(replyWithId).await()
            
            // Increment reply count
            val postRef = getCommunityRef().child("posts").child(postId)
            val snapshot = postRef.get().await()
            val currentReplies = snapshot.child("replies").getValue(Int::class.java) ?: 0
            postRef.child("replies").setValue(currentReplies + 1).await()
            
            Result.success(replyId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== PARTNER CONNECTION OPERATIONS ====================
    suspend fun savePartnerConnection(partner: PartnerConnection): Result<String> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val partnerId = getPartnersRef().child("connections").push().key ?: ""
            val partnerWithId = partner.copy(id = partnerId, userId = userId)
            getPartnersRef().child("connections").child(userId).child(partnerId).setValue(partnerWithId).await()
            Result.success(partnerId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePartnerConnection(partner: PartnerConnection): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            getPartnersRef().child("connections").child(userId).child(partner.id).setValue(partner).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePartnerConnection(partnerId: String): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            getPartnersRef().child("connections").child(userId).child(partnerId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getPartnerConnections(): Flow<List<PartnerConnection>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = getPartnersRef().child("connections").child(userId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val partners = snapshot.children.mapNotNull {
                        it.getValue(PartnerConnection::class.java)
                    }
                    trySend(partners)
                }

                override fun onCancelled(error: DatabaseError) {
                    close(Exception(error.message))
                }
            })

        awaitClose { getPartnersRef().child("connections").child(userId).removeEventListener(listener) }
    }

    suspend fun sendPartnerAlert(alert: PartnerAlert): Result<String> {
        return try {
            val alertId = getPartnersRef().child("alerts").push().key ?: ""
            val alertWithId = alert.copy(id = alertId)
            getPartnersRef().child("alerts").child(alert.partnerId).child(alertId).setValue(alertWithId).await()
            Result.success(alertId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getPartnerAlerts(partnerId: String): Flow<List<PartnerAlert>> = callbackFlow {
        val listener = getPartnersRef().child("alerts").child(partnerId)
            .orderByChild("timestamp")
            .limitToLast(50)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val alerts = snapshot.children.mapNotNull {
                        it.getValue(PartnerAlert::class.java)
                    }.reversed()
                    trySend(alerts)
                }

                override fun onCancelled(error: DatabaseError) {
                    close(Exception(error.message))
                }
            })

        awaitClose { getPartnersRef().child("alerts").child(partnerId).removeEventListener(listener) }
    }

    suspend fun markAlertAsRead(alertId: String, partnerId: String): Result<Unit> {
        return try {
            getPartnersRef().child("alerts").child(partnerId).child(alertId).child("read").setValue(true).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== CHAT MESSAGES OPERATIONS ====================
    // Now using Firestore for cross-platform messaging compatibility
    private fun getMessagesCollection() = firestore.collection("messages")
    
    suspend fun saveChatMessage(message: ChatMessage): Result<String> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            println("DEBUG: Saving chat message: ${message.text}")
            println("DEBUG: Message fields - patientId: ${message.patientId}, doctorId: ${message.doctorId}, senderId: ${message.senderId}")
            
            val messageData = mapOf(
                "patientId" to message.patientId,
                "doctorId" to message.doctorId,
                "senderId" to message.senderId,
                "receiverId" to message.receiverId,
                "senderType" to message.senderType,
                "text" to message.text,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "read" to message.read,
                "type" to message.type
            )
            val docRef = getMessagesCollection().document()
            docRef.set(messageData).await()
            println("DEBUG: Chat message saved successfully with ID: ${docRef.id}")
            Result.success(docRef.id)
        } catch (e: Exception) {
            println("DEBUG: Failed to save chat message: ${e.message}")
            Result.failure(e)
        }
    }

    fun getChatMessages(category: String? = null): Flow<List<ChatMessage>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        try {
            // Query Firestore messages collection with error handling
            val query = if (category != null && category == "DOCTOR_CHAT") {
                // For doctor chat, get messages where user is either patient or sender
                getMessagesCollection()
                    .whereEqualTo("patientId", userId)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(100)
            } else {
                // For AI chat and others, get messages where user is involved
                getMessagesCollection()
                    .whereEqualTo("senderId", userId)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(100)
            }
            
            val listenerRegistration: ListenerRegistration = query.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("DEBUG: Firestore query error: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                
                try {
                    val messages = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            val data = doc.data
                            val message = ChatMessage(
                                id = doc.id,
                                text = data?.get("text") as? String ?: "",
                                isUser = data?.get("senderType") == "patient",
                                timestamp = (data?.get("timestamp") as? com.google.firebase.Timestamp)?.seconds?.times(1000) ?: System.currentTimeMillis(),
                                category = if (data?.get("doctorId") != null) "DOCTOR_CHAT" else "AI_CHAT",
                                doctorId = data?.get("doctorId") as? String ?: "",
                                patientId = data?.get("patientId") as? String ?: "",
                                senderId = data?.get("senderId") as? String ?: "",
                                receiverId = data?.get("receiverId") as? String ?: "",
                                senderType = data?.get("senderType") as? String ?: "patient",
                                read = data?.get("read") as? Boolean ?: false,
                                type = data?.get("type") as? String ?: "TEXT"
                            )
                            println("DEBUG: Retrieved message: ${message.text} from ${message.senderId}")
                            message
                        } catch (e: Exception) {
                            println("DEBUG: Failed to parse message: ${e.message}")
                            null
                        }
                    }?.sortedBy { it.timestamp } ?: emptyList()
                    
                    println("DEBUG: Total messages retrieved: ${messages.size}")
                    trySend(messages)
                } catch (e: Exception) {
                    println("DEBUG: Error processing messages: ${e.message}")
                    trySend(emptyList())
                }
            }

            awaitClose { 
                try {
                    listenerRegistration.remove()
                } catch (e: Exception) {
                    // Ignore cleanup errors
                }
            }
        } catch (e: Exception) {
            println("DEBUG: Failed to setup Firestore query: ${e.message}")
            trySend(emptyList())
            close(e)
        }
    }

    // ==================== USER INSIGHTS OPERATIONS ====================
    suspend fun saveUserInsight(insight: UserInsight): Result<String> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val insightId = getInsightsRef().child(userId).push().key ?: ""
            val insightWithId = insight.copy(id = insightId, userId = userId)
            getInsightsRef().child(userId).child(insightId).setValue(insightWithId).await()
            Result.success(insightId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserInsights(): Flow<List<UserInsight>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = getInsightsRef().child(userId)
            .orderByChild("generatedAt")
            .limitToLast(50)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val insights = snapshot.children.mapNotNull {
                        it.getValue(UserInsight::class.java)
                    }.sortedByDescending { it.generatedAt }
                    trySend(insights)
                }

                override fun onCancelled(error: DatabaseError) {
                    close(Exception(error.message))
                }
            })

        awaitClose { getInsightsRef().child(userId).removeEventListener(listener) }
    }

    suspend fun markInsightAsRead(insightId: String): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            getInsightsRef().child(userId).child(insightId).child("isRead").setValue(true).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== WELLNESS ACTIVITIES OPERATIONS ====================
    suspend fun saveWellnessActivity(activity: WellnessActivity): Result<String> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val activityId = getWellnessRef().child(userId).push().key ?: ""
            val activityWithId = activity.copy(id = activityId, userId = userId)
            getWellnessRef().child(userId).child(activityId).setValue(activityWithId).await()
            Result.success(activityId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getWellnessActivities(): Flow<List<WellnessActivity>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = getWellnessRef().child(userId)
            .orderByChild("completedAt")
            .limitToLast(30)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val activities = snapshot.children.mapNotNull {
                        it.getValue(WellnessActivity::class.java)
                    }.sortedByDescending { it.completedAt }
                    trySend(activities)
                }

                override fun onCancelled(error: DatabaseError) {
                    close(Exception(error.message))
                }
            })

        awaitClose { getWellnessRef().child(userId).removeEventListener(listener) }
    }

    // ==================== FOOD LOGS OPERATIONS ====================
    suspend fun saveFoodLog(foodLog: FoodLog): Result<String> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val logId = getFoodLogsRef().child(userId).push().key ?: ""
            val logWithId = foodLog.copy(id = logId, userId = userId)
            getFoodLogsRef().child(userId).child(logId).setValue(logWithId).await()
            Result.success(logId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getFoodLogs(): Flow<List<FoodLog>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(emptyList())
            close(Exception("User not authenticated"))
            return@callbackFlow
        }

        val listener = getFoodLogsRef().child(userId)
            .orderByChild("timestamp")
            .limitToLast(50)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val logs = snapshot.children.mapNotNull {
                        it.getValue(FoodLog::class.java)
                    }.sortedByDescending { it.timestamp }
                    trySend(logs)
                }

                override fun onCancelled(error: DatabaseError) {
                    close(Exception(error.message))
                }
            })

        awaitClose { getFoodLogsRef().child(userId).removeEventListener(listener) }
    }
}

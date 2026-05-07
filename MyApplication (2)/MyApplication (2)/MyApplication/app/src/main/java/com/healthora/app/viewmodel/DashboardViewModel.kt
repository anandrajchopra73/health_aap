package com.healthora.app.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.healthora.app.model.ChatMessage
import com.healthora.app.model.CommunityPost
import com.healthora.app.model.FoodLog
import com.healthora.app.model.Medicine
import com.healthora.app.model.PartnerAlert
import com.healthora.app.model.PartnerConnection
import com.healthora.app.model.SymptomLog
import com.healthora.app.model.UserInsight
import com.healthora.app.model.VitalRecord
import com.healthora.app.model.WellnessActivity
import com.healthora.app.repository.ConnectedDoctor
import com.healthora.app.repository.DoctorAlert
import com.healthora.app.repository.DoctorPatientRepository
import com.healthora.app.repository.DoctorProfile
import com.healthora.app.repository.RealtimeDatabaseRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardViewModel : ViewModel() {

    private val repository = RealtimeDatabaseRepository()
    private val doctorPatientRepository = DoctorPatientRepository()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    fun today(): String = dateFormat.format(Date())
    
    private fun getCurrentUserId(): String? = repository.getCurrentUserId()

    // ── Medicines ──────────────────────────────────────────────────────────
    val medicines = mutableStateListOf<Medicine>()

    val takenCount get() = medicines.count { it.isTaken }
    val missedCount get() = medicines.count { it.isMissed }
    val pendingCount get() = medicines.count { !it.isTaken && !it.isMissed }

    init {
        // Fetch doctors even without authentication (public data)
        viewModelScope.launch {
            doctorPatientRepository.getAllDoctors().collectLatest { doctors ->
                println("DEBUG: Received doctors from repository: ${doctors.size}")
                availableDoctors.clear()
                availableDoctors.addAll(doctors)
                println("DEBUG: availableDoctors list size: ${availableDoctors.size}")
            }
        }
        
        // Only fetch personal data if user is authenticated
        val currentUserId = repository.getCurrentUserId()
        println("DEBUG: DashboardViewModel init - currentUserId: $currentUserId")
        if (currentUserId != null) {
            println("DEBUG: User is authenticated, fetching personal data...")
            viewModelScope.launch {
                repository.getMedicines().collectLatest { meds ->
                    medicines.clear()
                    medicines.addAll(meds)
                }
            }

            viewModelScope.launch {
                repository.getSymptomLogs().collectLatest { logs ->
                    symptomLogs.clear()
                    symptomLogs.addAll(logs.sortedByDescending { it.timestamp })
                }
            }

            viewModelScope.launch {
                repository.getVitalRecords().collectLatest { vitals ->
                    vitalRecords.clear()
                    vitalRecords.addAll(vitals.sortedByDescending { it.timestamp })
                }
            }

            viewModelScope.launch {
                repository.getPartnerConnections().collectLatest { partners ->
                    partnerConnections.clear()
                    partnerConnections.addAll(partners)
                }
            }

            viewModelScope.launch {
                doctorPatientRepository.getDoctorAlerts().collectLatest { alerts ->
                    doctorAlerts.clear()
                    doctorAlerts.addAll(alerts)
                }
            }
            viewModelScope.launch {
                doctorPatientRepository.getConnectedDoctors().collectLatest { doctors ->
                    connectedDoctors.clear()
                    connectedDoctors.addAll(doctors)
                }
            }
            viewModelScope.launch {
                doctorPatientRepository.getAllDoctors().collectLatest { doctors ->
                    println("DEBUG: Received doctors from repository: ${doctors.size}")
                    availableDoctors.clear()
                    availableDoctors.addAll(doctors)
                    println("DEBUG: availableDoctors list size: ${availableDoctors.size}")
                }
            }

            viewModelScope.launch {
                repository.getCommunityPosts().collectLatest { posts ->
                    communityPosts.clear()
                    communityPosts.addAll(posts)
                }
            }

            viewModelScope.launch {
                repository.getChatMessages().collectLatest { messages ->
                    chatMessages.clear()
                    chatMessages.addAll(messages)
                    
                    // Also update the filtered lists
                    aiChatMessages.clear()
                    aiChatMessages.addAll(messages.filter { it.category == "AI_CHAT" })
                    
                    doctorChatMessages.clear()
                    doctorChatMessages.addAll(messages.filter { it.category == "DOCTOR_CHAT" })
                    
                    // Update reactive flow
                    _doctorMessagesFlow.value = doctorChatMessages.toList()
                }
            }

            viewModelScope.launch {
                repository.getUserInsights().collectLatest { insights ->
                    userInsights.clear()
                    userInsights.addAll(insights)
                }
            }

            viewModelScope.launch {
                repository.getWellnessActivities().collectLatest { activities ->
                    wellnessActivities.clear()
                    wellnessActivities.addAll(activities)
                }
            }

            viewModelScope.launch {
                repository.getFoodLogs().collectLatest { logs ->
                    foodLogs.clear()
                    foodLogs.addAll(logs)
                }
            }
        }
    }

    fun addMedicine(name: String, dose: String, time: String) {
        if (name.isNotBlank()) {
            viewModelScope.launch {
                val medicine = Medicine(
                    id = "",
                    name = name,
                    dose = dose,
                    timeLabel = time,
                    timestamp = Date()
                )
                repository.saveMedicine(medicine).onFailure { e ->
                    e.printStackTrace()
                }
            }
        }
    }

    fun markTaken(id: String) {
        viewModelScope.launch {
            val medicine = medicines.find { it.id == id } ?: return@launch
            val updated = medicine.copy(isTaken = true, isMissed = false)
            repository.updateMedicine(updated).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    fun markMissed(id: String) {
        viewModelScope.launch {
            val medicine = medicines.find { it.id == id } ?: return@launch
            val updated = medicine.copy(isMissed = true, isTaken = false)
            repository.updateMedicine(updated).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    fun deleteMedicine(id: String) {
        viewModelScope.launch {
            repository.deleteMedicine(id).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    // ── Symptom Logs ──────────────────────────────────────────────────────
    val symptomLogs = mutableStateListOf<SymptomLog>()

    var todayMood = mutableStateOf("Neutral")
    var todayPain = mutableStateOf(0)
    var todayStress = mutableStateOf(0)
    var todayEnergy = mutableStateOf(5)
    var todayFeelText = mutableStateOf("")

    fun saveTodayLog() {
        viewModelScope.launch {
            val log = SymptomLog(
                date = today(),
                feelDescription = todayFeelText.value,
                painLevel = todayPain.value,
                stressLevel = todayStress.value,
                mood = todayMood.value,
                energyLevel = todayEnergy.value,
                timestamp = Date()
            )
            repository.saveSymptomLog(log).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    val latestSymptomLog get() = symptomLogs.firstOrNull()

    // ── Health Records (Vital Records) ────────────────────────────────────
    val vitalRecords = mutableStateListOf<VitalRecord>()

    var inputSugar = mutableStateOf("")
    var inputBpSystolic = mutableStateOf("")
    var inputBpDiastolic = mutableStateOf("")
    var inputHeartRate = mutableStateOf("")

    fun addVitalRecord() {
        viewModelScope.launch {
            val record = VitalRecord(
                date = today(),
                sugarMgDl = inputSugar.value.toIntOrNull() ?: 0,
                bpSystolic = inputBpSystolic.value.toIntOrNull() ?: 0,
                bpDiastolic = inputBpDiastolic.value.toIntOrNull() ?: 0,
                heartRateBpm = inputHeartRate.value.toIntOrNull() ?: 0,
                timestamp = Date()
            )
            repository.saveVitalRecord(record).onSuccess {
                inputSugar.value = ""
                inputBpSystolic.value = ""
                inputBpDiastolic.value = ""
                inputHeartRate.value = ""
            }.onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    fun deleteVitalRecord(recordId: String) {
        viewModelScope.launch {
            repository.deleteVitalRecord(recordId).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    val latestVital get() = vitalRecords.lastOrNull()

    // ── Community Posts ───────────────────────────────────────────────────
    val communityPosts = mutableStateListOf<CommunityPost>()

    fun addCommunityPost(text: String, emoji: String) {
        if (text.isNotBlank()) {
            viewModelScope.launch {
                val post = CommunityPost(
                    id = "",
                    text = text,
                    emoji = emoji,
                    timestamp = System.currentTimeMillis()
                )
                repository.saveCommunityPost(post).onFailure { e ->
                    e.printStackTrace()
                }
            }
        }
    }

    fun likeCommunityPost(postId: String) {
        viewModelScope.launch {
            repository.likeCommunityPost(postId).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    // ── Chat Messages ───────────────────────────────────────────────────────
    val chatMessages = mutableStateListOf<ChatMessage>()
    val aiChatMessages = mutableStateListOf<ChatMessage>()
    val doctorChatMessages = mutableStateListOf<ChatMessage>()
    
    // Reactive StateFlow for doctor-specific messages
    private val _doctorMessagesFlow = MutableStateFlow<List<ChatMessage>>(emptyList())
    val doctorMessagesFlow: StateFlow<List<ChatMessage>> = _doctorMessagesFlow.asStateFlow()

    fun sendChatMessage(text: String, category: String = "AI_CHAT", isUser: Boolean = true, doctorId: String = "") {
        if (text.isNotBlank()) {
            viewModelScope.launch {
                val userId = getCurrentUserId() ?: return@launch
                val message = ChatMessage(
                    id = "",
                    text = text,
                    isUser = isUser,
                    category = category,
                    doctorId = doctorId,
                    patientId = if (category == "DOCTOR_CHAT") userId else "",
                    senderId = userId,
                    receiverId = if (category == "DOCTOR_CHAT") doctorId else "",
                    senderType = "patient",
                    read = false,
                    type = "TEXT"
                )
                repository.saveChatMessage(message).onFailure { e ->
                    e.printStackTrace()
                }
            }
        }
    }

    fun getDoctorChatMessages(doctorId: String = ""): List<ChatMessage> {
        return if (doctorId.isEmpty()) {
            doctorChatMessages.toList() // All doctor messages
        } else {
            doctorChatMessages.filter { it.doctorId == doctorId }
        }
    }

    fun getAiChatMessages(): List<ChatMessage> {
        return aiChatMessages.toList() // Return the pre-filtered list
    }

    // ── User Insights ───────────────────────────────────────────────────────
    val userInsights = mutableStateListOf<UserInsight>()

    fun generateInsight(title: String, description: String, emoji: String, type: String, severity: String = "INFO") {
        viewModelScope.launch {
            val insight = UserInsight(
                id = "",
                title = title,
                description = description,
                emoji = emoji,
                type = type,
                severity = severity
            )
            repository.saveUserInsight(insight).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    fun markInsightRead(insightId: String) {
        viewModelScope.launch {
            repository.markInsightAsRead(insightId).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    // ── Wellness Activities ───────────────────────────────────────────────────
    val wellnessActivities = mutableStateListOf<WellnessActivity>()

    fun completeWellnessActivity(emoji: String, title: String, desc: String, category: String, colorHex: String, durationMinutes: Int = 10) {
        viewModelScope.launch {
            val activity = WellnessActivity(
                id = "",
                emoji = emoji,
                title = title,
                desc = desc,
                category = category,
                colorHex = colorHex,
                durationMinutes = durationMinutes
            )
            repository.saveWellnessActivity(activity).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    // ── Food Logs ─────────────────────────────────────────────────────────────
    val foodLogs = mutableStateListOf<FoodLog>()

    fun logFood(foodName: String, category: String, mealType: String, notes: String = "") {
        if (foodName.isNotBlank()) {
            viewModelScope.launch {
                val log = FoodLog(
                    id = "",
                    foodName = foodName,
                    category = category,
                    mealType = mealType,
                    notes = notes
                )
                repository.saveFoodLog(log).onFailure { e ->
                    e.printStackTrace()
                }
            }
        }
    }

    // ── Partner Connections ────────────────────────────────────────────────────
    val partnerConnections = mutableStateListOf<PartnerConnection>()

    fun connectPartner(name: String, phone: String, relation: String) {
        if (name.isNotBlank()) {
            viewModelScope.launch {
                val partner = PartnerConnection(
                    id = "",
                    partnerName = name,
                    partnerPhone = phone,
                    partnerRelation = relation,
                    isConnected = true,
                    connectedAt = System.currentTimeMillis()
                )
                repository.savePartnerConnection(partner).onFailure { e ->
                    e.printStackTrace()
                }
            }
        }
    }

    fun updatePartnerAlertSettings(
        partnerId: String,
        alertMeds: Boolean,
        alertEmergency: Boolean,
        alertSymptoms: Boolean,
        alertVitals: Boolean
    ) {
        viewModelScope.launch {
            val partner = partnerConnections.find { it.id == partnerId } ?: return@launch
            val updated = partner.copy(
                alertMeds = alertMeds,
                alertEmergency = alertEmergency,
                alertSymptoms = alertSymptoms,
                alertVitals = alertVitals
            )
            repository.updatePartnerConnection(updated).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    fun deletePartner(partnerId: String) {
        viewModelScope.launch {
            repository.deletePartnerConnection(partnerId).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    // ── Daily Health Summary ───────────────────────────────────────────────
    fun saveDailySummary() {
        viewModelScope.launch {
            repository.saveDailyHealthSummary(
                date = today(),
                medicineCount = medicines.size,
                symptomsLogged = symptomLogs.count { it.date == today() },
                vitalRecordsCount = vitalRecords.count { it.date == today() }
            ).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    // ── Doctor Communication ─────────────────────────
    val doctorAlerts = mutableStateListOf<DoctorAlert>()
    val connectedDoctors = mutableStateListOf<ConnectedDoctor>()
    val availableDoctors = mutableStateListOf<DoctorProfile>()

    fun sendMessageToDoctor(doctorId: String, message: String) {
        println("DEBUG: DashboardViewModel.sendMessageToDoctor called with doctorId: $doctorId, message: $message")
        viewModelScope.launch {
            try {
                println("DEBUG: Attempting to send message to doctor...")
                val result = doctorPatientRepository.sendMessageToDoctor(doctorId, message)
                result.onSuccess { 
                    println("DEBUG: Message sent successfully to doctor $doctorId")
                }.onFailure { e ->
                    println("ERROR: Failed to send message to doctor: ${e.message}")
                    e.printStackTrace()
                }
            } catch (e: Exception) {
                println("ERROR: Exception in sendMessageToDoctor: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun shareDataWithDoctor(doctorId: String) {
        viewModelScope.launch {
            doctorPatientRepository.sharePatientDataWithDoctor(doctorId).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    fun revokeDataSharing(doctorId: String) {
        viewModelScope.launch {
            doctorPatientRepository.revokePatientDataSharing(doctorId).onFailure { e ->
                e.printStackTrace()
            }
        }
    }

    fun markDoctorAlertRead(alertId: String) {
        viewModelScope.launch {
            doctorPatientRepository.markAlertAsRead(alertId).onFailure { e ->
                e.printStackTrace()
            }
        }
    }
}

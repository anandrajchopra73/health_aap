package com.healthora.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthora.app.model.Medicine
import com.healthora.app.model.SymptomLog
import com.healthora.app.model.UserProfile
import com.healthora.app.model.VitalRecord
import com.healthora.app.repository.FirebaseDatabaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DashboardFirebaseViewModel : ViewModel() {
    private val databaseRepository = FirebaseDatabaseRepository()

    // User profile
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    // Vital records
    private val _vitalRecords = MutableStateFlow<List<VitalRecord>>(emptyList())
    val vitalRecords: StateFlow<List<VitalRecord>> = _vitalRecords.asStateFlow()

    // Symptom logs
    private val _symptomLogs = MutableStateFlow<List<SymptomLog>>(emptyList())
    val symptomLogs: StateFlow<List<SymptomLog>> = _symptomLogs.asStateFlow()

    // Medicines
    private val _medicines = MutableStateFlow<List<Medicine>>(emptyList())
    val medicines: StateFlow<List<Medicine>> = _medicines.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error state
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadRealtimeData()
    }

    private fun loadRealtimeData() {
        viewModelScope.launch {
            try {
                // Combine all data streams
                combine(
                    databaseRepository.getUserProfile(),
                    databaseRepository.getVitalRecords(),
                    databaseRepository.getSymptomLogs(),
                    databaseRepository.getMedicines()
                ) { profile, vitals, symptoms, meds ->
                    _userProfile.value = profile
                    _vitalRecords.value = vitals
                    _symptomLogs.value = symptoms
                    _medicines.value = meds
                    _isLoading.value = false
                }.collect {}
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load data: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    // Save vital record
    fun saveVitalRecord(vitalRecord: VitalRecord) {
        viewModelScope.launch {
            try {
                databaseRepository.saveVitalRecord(vitalRecord)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to save vital record: ${e.message}"
            }
        }
    }

    // Save symptom log
    fun saveSymptomLog(symptomLog: SymptomLog) {
        viewModelScope.launch {
            try {
                databaseRepository.saveSymptomLog(symptomLog)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to save symptom log: ${e.message}"
            }
        }
    }

    // Save medicine
    fun saveMedicine(medicine: Medicine) {
        viewModelScope.launch {
            try {
                databaseRepository.saveMedicine(medicine)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to save medicine: ${e.message}"
            }
        }
    }

    // Update user profile
    fun updateUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            try {
                databaseRepository.saveUserProfile(profile)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update profile: ${e.message}"
            }
        }
    }

    // Clear error message
    fun clearError() {
        _errorMessage.value = null
    }

    // Get latest vital record for dashboard
    fun getLatestVitalRecord(): VitalRecord? {
        return _vitalRecords.value.firstOrNull()
    }

    // Get recent symptom logs (last 5)
    fun getRecentSymptomLogs(): List<SymptomLog> {
        return _symptomLogs.value.take(5)
    }

    // Get today's medicines
    fun getTodayMedicines(): List<Medicine> {
        return _medicines.value.filter { !it.isTaken && !it.isMissed }
    }

    // Get health stats
    fun getHealthStats(): Map<String, Any> {
        val vitals = _vitalRecords.value
        val symptoms = _symptomLogs.value
        
        return mapOf<String, Any>(
            "avgBloodSugar" to (vitals.mapNotNull { it.sugarMgDl.takeIf { it > 0 } }.average().takeIf { !it.isNaN() } ?: 0.0),
            "avgSystolic" to (vitals.mapNotNull { it.bpSystolic.takeIf { it > 0 } }.average().takeIf { !it.isNaN() } ?: 0.0),
            "avgDiastolic" to (vitals.mapNotNull { it.bpDiastolic.takeIf { it > 0 } }.average().takeIf { !it.isNaN() } ?: 0.0),
            "avgHeartRate" to (vitals.mapNotNull { it.heartRateBpm.takeIf { it > 0 } }.average().takeIf { !it.isNaN() } ?: 0.0),
            "avgPainLevel" to (symptoms.map { it.painLevel }.average().takeIf { !it.isNaN() } ?: 0.0),
            "avgStressLevel" to (symptoms.map { it.stressLevel }.average().takeIf { !it.isNaN() } ?: 0.0),
            "totalRecords" to vitals.size,
            "totalSymptoms" to symptoms.size
        )
    }
}

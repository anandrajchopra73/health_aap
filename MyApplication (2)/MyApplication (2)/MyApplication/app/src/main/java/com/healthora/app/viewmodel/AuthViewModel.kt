package com.healthora.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthora.app.model.UserProfile
import com.healthora.app.repository.FirebaseAuthRepository
import com.healthora.app.repository.FirebaseDatabaseRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

class AuthViewModel : ViewModel() {
    private val authRepository = FirebaseAuthRepository()
    private val databaseRepository = FirebaseDatabaseRepository()

    // Login / Register credentials
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var confirmPassword by mutableStateOf("")
        private set

    // Authentication state
    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Patient questionnaire
    var profile by mutableStateOf(UserProfile())
        private set

    init {
        // Listen to authentication state changes
        viewModelScope.launch {
            authRepository.authStateFlow.collect { user ->
                _currentUser.value = user
                if (user != null) {
                    // Load user profile when authenticated
                    databaseRepository.getUserProfile().collect { userProfile ->
                        if (userProfile != null) {
                            profile = userProfile
                            
                            // Also ensure user exists in patients collection for doctors to see
                            val patientData: Map<String, Any> = mapOf(
                                "id" to user.uid,
                                "name" to userProfile.name,
                                "email" to (user.email ?: ""),
                                "age" to userProfile.age,
                                "gender" to userProfile.gender,
                                "disease" to userProfile.diseaseType,
                                "weightKg" to userProfile.weightKg,
                                "medicalHistory" to userProfile.medicalHistory,
                                "currentSymptoms" to userProfile.currentSymptoms,
                                "riskLevel" to "medium",
                                "createdAt" to (userProfile.createdAt?.time ?: System.currentTimeMillis()),
                                "updatedAt" to System.currentTimeMillis()
                            )
                            databaseRepository.savePatientToCollection(user.uid, patientData)
                        }
                    }
                }
            }
        }
    }

    fun updateEmail(value: String) { 
        email = value 
        _errorMessage.value = null
    }
    
    fun updatePassword(value: String) { 
        password = value 
        _errorMessage.value = null
    }
    
    fun updateConfirmPassword(value: String) { 
        confirmPassword = value 
        _errorMessage.value = null
    }

    fun updateName(value: String)            { profile = profile.copy(name = value) }
    fun updateAge(value: String)             { profile = profile.copy(age = value) }
    fun updateGender(value: String)          { profile = profile.copy(gender = value) }
    fun updateWeight(value: String)          { profile = profile.copy(weightKg = value) }
    fun updateDiseaseType(value: String)     { profile = profile.copy(diseaseType = value) }
    fun updateMedicalHistory(value: String)  { profile = profile.copy(medicalHistory = value) }
    fun updateSymptoms(value: String)        { profile = profile.copy(currentSymptoms = value) }

    fun isRegistrationValid(): Boolean =
        email.isNotBlank() && password.length >= 6 && password == confirmPassword

    fun signIn() {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Please fill in all fields"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = authRepository.signIn(email, password)
            result.fold(
                onSuccess = { 
                    // Sign in successful, authStateFlow will handle the state update
                },
                onFailure = { error ->
                    _errorMessage.value = error.message ?: "Sign in failed"
                }
            )
            _isLoading.value = false
        }
    }

    fun signUp() {
        if (!isRegistrationValid()) {
            _errorMessage.value = "Please fill in all fields correctly"
            return
        }

        // Prevent multiple simultaneous registration attempts
        if (_isLoading.value) {
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val authResult = authRepository.signUp(email, password)
            authResult.fold(
                onSuccess = { user ->
                    // Save user profile to Firestore
                    val profileWithTimestamp = profile.copy(
                        createdAt = Date(),
                        updatedAt = Date()
                    )
                    val profileResult = databaseRepository.saveUserProfile(profileWithTimestamp)
                    profileResult.fold(
                        onSuccess = { 
                            // Registration successful
                        },
                        onFailure = { error ->
                            _errorMessage.value = "Profile save failed: ${error.message}"
                        }
                    )
                },
                onFailure = { error ->
                    _errorMessage.value = error.message ?: "Registration failed"
                }
            )
            _isLoading.value = false
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            // Clear local state
            email = ""
            password = ""
            confirmPassword = ""
            profile = UserProfile()
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    suspend fun saveUserProfile(): Result<Unit> {
        return databaseRepository.saveUserProfile(profile)
    }
}

package com.healthora.app.model

import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.Date

@IgnoreExtraProperties
data class UserProfile(
    val name: String = "",
    val age: String = "",
    val gender: String = "",           // Male / Female / Other / Prefer not to say
    val weightKg: String = "",
    val diseaseType: String = "",      // Diabetes, Heart, Cancer, Other
    val medicalHistory: String = "",
    val currentSymptoms: String = "",
    val createdAt: Date? = null,
    val updatedAt: Date? = null
) {
    // Empty constructor for Firebase
    constructor() : this("", "", "", "", "", "", "", null, null)
}

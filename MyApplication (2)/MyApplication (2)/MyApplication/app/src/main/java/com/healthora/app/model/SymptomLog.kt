package com.healthora.app.model

import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.Date

@IgnoreExtraProperties
data class SymptomLog(
    val date: String = "",
    val feelDescription: String = "",
    val painLevel: Int = 0,     // 0–10
    val stressLevel: Int = 0,   // 0–10
    val mood: String = "Neutral",
    val energyLevel: Int = 5,   // 0–10
    val timestamp: Date? = null
) {
    // Empty constructor for Firebase
    constructor() : this("", "", 0, 0, "Neutral", 5, null)
}

package com.healthora.app.model

import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.Date

@IgnoreExtraProperties
data class Medicine(
    val id: String = "",
    val name: String = "",
    val dose: String = "",        // e.g. "500mg"
    val timeLabel: String = "",   // e.g. "8:00 AM"
    val isTaken: Boolean = false,
    val isMissed: Boolean = false,
    val timestamp: Date? = null
) {
    // Empty constructor for Firebase
    constructor() : this("", "", "", "", false, false, null)
    
    val status: MedicineStatus
        get() = when {
            isTaken  -> MedicineStatus.TAKEN
            isMissed -> MedicineStatus.MISSED
            else     -> MedicineStatus.PENDING
        }
}

enum class MedicineStatus { TAKEN, MISSED, PENDING }

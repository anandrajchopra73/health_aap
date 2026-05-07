package com.healthora.app.model

import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.Date

@IgnoreExtraProperties
data class VitalRecord(
    val date: String = "",
    val sugarMgDl: Int = 0,
    val bpSystolic: Int = 0,
    val bpDiastolic: Int = 0,
    val heartRateBpm: Int = 0,
    val timestamp: Date? = null
) {
    // Empty constructor for Firebase
    constructor() : this("", 0, 0, 0, 0, null)
}

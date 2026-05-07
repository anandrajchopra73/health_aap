package com.healthora.app.model

import com.google.firebase.database.IgnoreExtraProperties
import java.util.Date

@IgnoreExtraProperties
data class PartnerConnection(
    val id: String = "",
    val userId: String = "",          // Current user (patient)
    val partnerUserId: String = "",     // Partner's user ID (if registered)
    val partnerName: String = "",
    val partnerPhone: String = "",
    val partnerRelation: String = "",   // Spouse, Parent, Child, Caregiver
    val isConnected: Boolean = false,
    val connectedAt: Long = System.currentTimeMillis(),
    
    // Alert preferences
    val alertMeds: Boolean = true,
    val alertEmergency: Boolean = true,
    val alertSymptoms: Boolean = false,
    val alertVitals: Boolean = false,
    
    // Partner access permissions
    val canViewMedicines: Boolean = true,
    val canViewSymptoms: Boolean = false,
    val canViewVitals: Boolean = false,
    val canAddReminders: Boolean = true
) {
    constructor() : this("", "", "", "", "", "", false, 0, true, true, false, false, true, false, false, true)
}

@IgnoreExtraProperties
data class PartnerAlert(
    val id: String = "",
    val patientId: String = "",
    val partnerId: String = "",
    val alertType: String = "",      // MEDICINE_MISSED, EMERGENCY, HIGH_PAIN, ABNORMAL_VITALS
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val severity: String = "NORMAL"  // NORMAL, HIGH, CRITICAL
) {
    constructor() : this("", "", "", "", "", 0, false, "NORMAL")
}

package com.healthora.app.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class ChatMessage(
    val id: String = "",
    val text: String = "",
    val isUser: Boolean = true,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String = "AI_CHAT",  // AI_CHAT, DOCTOR_CHAT, SUPPORT, EMERGENCY
    val doctorId: String = "",  // For doctor-specific messages
    val patientId: String = "",  // Patient ID for cross-platform messaging
    val senderId: String = "",  // ID of the sender
    val receiverId: String = "",  // ID of the receiver
    val senderType: String = "patient",  // 'patient' or 'doctor'
    val read: Boolean = false,
    val type: String = "TEXT"
) {
    constructor() : this("", "", true, 0, "AI_CHAT", "", "", "", "", "patient", false, "TEXT")

    val timeAgo: String
        get() {
            val diff = System.currentTimeMillis() - timestamp
            return when {
                diff < 60000 -> "now"
                diff < 3600000 -> "${diff / 60000}m"
                diff < 86400000 -> "${diff / 3600000}h"
                else -> "${diff / 86400000}d"
            }
        }
}

@IgnoreExtraProperties
data class WellnessActivity(
    val id: String = "",
    val emoji: String = "",
    val title: String = "",
    val desc: String = "",
    val category: String = "",  // Meditation, Dance, Yoga, Exercise
    val colorHex: String = "",  // Stored as hex string for serialization
    val completedAt: Long = System.currentTimeMillis(),
    val durationMinutes: Int = 0,
    val userId: String = ""
) {
    constructor() : this("", "", "", "", "", "", 0, 0, "")
}

@IgnoreExtraProperties
data class FoodLog(
    val id: String = "",
    val foodName: String = "",
    val category: String = "",  // RECOMMENDED or AVOIDED
    val mealType: String = "",  // Breakfast, Lunch, Dinner, Snack
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = "",
    val userId: String = ""
) {
    constructor() : this("", "", "", "", 0, "", "")
}

@IgnoreExtraProperties
data class UserInsight(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val emoji: String = "",
    val type: String = "",  // TREND, ALERT, RECOMMENDATION, SCORE
    val severity: String = "INFO",  // INFO, WARNING, CRITICAL
    val generatedAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val userId: String = ""
) {
    constructor() : this("", "", "", "", "", "INFO", 0, false, "")
}

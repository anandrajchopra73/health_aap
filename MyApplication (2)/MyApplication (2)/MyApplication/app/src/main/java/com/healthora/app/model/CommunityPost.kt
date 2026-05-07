package com.healthora.app.model

import com.google.firebase.database.IgnoreExtraProperties
import java.util.Date

@IgnoreExtraProperties
data class CommunityPost(
    val id: String = "",
    val text: String = "",
    val emoji: String = "😊",
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val replies: Int = 0,
    val userId: String = "",  // Anonymous user identifier
    val isAnonymous: Boolean = true
) {
    constructor() : this("", "", "😊", 0, 0, 0, "", true)

    // Transient property - computed locally, not stored in Firebase
    val isOwn: Boolean get() = false

    val timeAgo: String
        get() {
            val diff = System.currentTimeMillis() - timestamp
            return when {
                diff < 60000 -> "Just now"
                diff < 3600000 -> "${diff / 60000} min ago"
                diff < 86400000 -> "${diff / 3600000} hr ago"
                diff < 172800000 -> "Yesterday"
                else -> "${diff / 86400000} days ago"
            }
        }
}

@IgnoreExtraProperties
data class CommunityReply(
    val id: String = "",
    val postId: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String = "",
    val isAnonymous: Boolean = true
) {
    constructor() : this("", "", "", 0, "", true)
}

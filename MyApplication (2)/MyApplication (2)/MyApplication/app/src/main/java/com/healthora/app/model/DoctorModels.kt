package com.healthora.app.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class DoctorMessage(
    val id: String = "",
    val patientId: String = "",
    val doctorId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val text: String = "",
    val timestamp: Long = 0,
    val read: Boolean = false,
    val type: String = "TEXT",
    val patientName: String = ""
) {
    constructor() : this("", "", "", "", "", "", 0, false, "TEXT", "")
}

@IgnoreExtraProperties
data class DoctorProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val specialty: String = "",
    val experience: String = "",
    val rating: Float = 0f,
    val available: Boolean = true,
    val profileImageUrl: String = ""
) {
    constructor() : this("", "", "", "", "", 0f, true, "")
}

@IgnoreExtraProperties
data class DoctorAlert(
    val id: String = "",
    val patientId: String = "",
    val doctorId: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = 0,
    val read: Boolean = false,
    val severity: String = "INFO"
) {
    constructor() : this("", "", "", "", "", 0, false, "INFO")
}

@IgnoreExtraProperties
data class ConnectedDoctor(
    val id: String = "",
    val patientId: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorSpecialty: String = "",
    val connectedAt: Long = 0,
    val active: Boolean = true
) {
    constructor() : this("", "", "", "", "", 0, true)
}

@IgnoreExtraProperties
data class PatientDoctorShare(
    val patientId: String = "",
    val doctorId: String = "",
    val sharedAt: Long = 0,
    val active: Boolean = true,
    val revokedAt: Long? = null
) {
    constructor() : this("", "", 0, true, null)
}

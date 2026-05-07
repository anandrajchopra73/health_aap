package com.healthora.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthora.app.model.ChatMessage
import com.healthora.app.repository.DoctorProfile
import com.healthora.app.repository.DoctorPatientRepository
import com.healthora.app.repository.RealtimeDatabaseRepository
import com.healthora.app.viewmodel.AuthViewModel
import com.healthora.app.viewmodel.DashboardViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ── AI response logic ─────────────────────────────────────────────────────────
private fun generateAIReply(userMessage: String, disease: String): String {
    val msg = userMessage.lowercase()
    return when {
        msg.contains("pain")       -> "I understand you're experiencing pain. For $disease patients, mild pain can be managed with rest and prescribed medication. If pain is severe or sudden, please contact your doctor immediately. 🩺"
        msg.contains("sugar") || msg.contains("glucose") -> "Managing blood sugar is crucial. For $disease, try eating smaller meals throughout the day, staying hydrated, and monitoring regularly. Share your logs with your doctor if levels stay high. 📊"
        msg.contains("stress") || msg.contains("anxiety") -> "Stress can worsen $disease symptoms. Try deep breathing, a short walk, or our Insights section for guided meditation. You are not alone. 🧘"
        msg.contains("medicine") || msg.contains("medication") -> "Never skip prescribed medications. If you experience side effects or have questions, connect with your doctor via this app. I can help you prepare questions to ask. 💊"
        msg.contains("diet") || msg.contains("food") || msg.contains("eat") -> "For $disease, a balanced diet is key. Visit the Insights tab for personalized food recommendations. In general, reduce processed foods and increase vegetables and lean protein. 🥗"
        msg.contains("exercise") || msg.contains("yoga") -> "Light exercise like walking, yoga, or stretching is beneficial for $disease patients. Even 20 minutes daily can significantly improve your health. Check our Yoga section! 🧘"
        msg.contains("doctor") || msg.contains("appointment") -> "You can request a doctor consultation through this app. Your dashboard data (vitals, symptom logs, medicine history) will be shared with the doctor automatically for better consultation. 👨‍⚕️"
        msg.contains("emergency") || msg.contains("help") -> "⚠️ If this is an emergency, please call 108 (Ambulance) immediately. You can also use the Emergency button below to notify your family. Your safety is our priority!"
        msg.contains("sleep") -> "Good sleep is essential for recovery. Aim for 7-8 hours. Avoid screens before bed and try our Sleep Sounds meditation in the Insights section. 😴"
        msg.contains("hello") || msg.contains("hi") || msg.contains("hey") -> "Hello! I'm Healthora AI, your 24/7 health assistant. I'm here to help with health questions, connect you to doctors, or guide you through the app. How are you feeling today? 🌿"
        else -> "Thank you for sharing. Based on your health profile ($disease), I suggest logging this in your symptom diary and consulting your doctor if it persists. Your wellbeing matters! Would you like me to connect you with a doctor? 💙"
    }
}

enum class MessageSection { AI_CHAT, DOCTOR, REPORT_ANALYSIS, SUPPORT, EMERGENCY }

@Composable
fun MessagesScreen(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    onBack: () -> Unit
) {
    var activeSection by remember { mutableStateOf(MessageSection.AI_CHAT) }
    val chatMessages = dashboardViewModel.chatMessages
    var selectedDoctorId by remember { mutableStateOf<String?>(null) }
    var showDoctorChat by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF001A2E), Color(0xFF0A2D47))))) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header
            Box(modifier = Modifier.fillMaxWidth()
                .background(Color(0xFF0D1F35)).padding(horizontal = 8.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                    Column {
                        Text("📩 Messages & Support", color = Color.White,
                            fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("AI · Doctor · Emergency · Customer Support",
                            color = Color.White.copy(0.5f), fontSize = 12.sp)
                    }
                }
            }

            // Section picker
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF0D1F35))
                .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "🤖" to MessageSection.AI_CHAT,
                    "👨‍⚕️" to MessageSection.DOCTOR,
                    "📋" to MessageSection.REPORT_ANALYSIS,
                    "🎧" to MessageSection.SUPPORT,
                    "🚨" to MessageSection.EMERGENCY
                ).forEach { (emoji, section) ->
                    Box(modifier = Modifier.clip(RoundedCornerShape(12.dp))
                        .background(if (activeSection == section) Color(0xFF00BCD4).copy(0.3f)
                                    else Color.White.copy(0.07f))
                        .clickable { activeSection = section }
                        .padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(emoji, fontSize = 22.sp)
                    }
                }
            }

            // Content
            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                if (showDoctorChat && selectedDoctorId != null) {
                    DoctorChatScreen(
                        doctorId = selectedDoctorId!!,
                        dashboardViewModel = dashboardViewModel,
                        onBack = { 
                            showDoctorChat = false
                            selectedDoctorId = null
                        }
                    )
                } else {
                    when (activeSection) {
                        MessageSection.AI_CHAT          -> AiChatSection(authViewModel, dashboardViewModel)
                        MessageSection.DOCTOR           -> DoctorSection(dashboardViewModel) { doctorId ->
                            selectedDoctorId = doctorId
                            showDoctorChat = true
                        }
                        MessageSection.REPORT_ANALYSIS  -> ReportAnalysisSection(authViewModel, dashboardViewModel)
                        MessageSection.SUPPORT          -> CustomerSupportSection()
                        MessageSection.EMERGENCY        -> EmergencySection()
                    }
                }
            }
        }
    }
}

// ── 5.1 AI Chat ───────────────────────────────────────────────────────────────
@Composable
private fun AiChatSection(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel
) {
    val disease = authViewModel.profile.diseaseType.ifBlank { "your condition" }
    val name = authViewModel.profile.name.ifBlank { "Friend" }
    val messages = dashboardViewModel.getAiChatMessages() // Only AI chat messages
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(state = listState, modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(messages, key = { it.id }) { msg ->
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start) {
                    if (!msg.isUser) {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape)
                            .background(Color(0xFF00BCD4).copy(0.3f)),
                            contentAlignment = Alignment.Center) { Text("🤖", fontSize = 16.sp) }
                        Spacer(Modifier.width(8.dp))
                    }
                    Box(modifier = Modifier.widthIn(max = 280.dp)
                        .clip(RoundedCornerShape(if (msg.isUser) 16.dp else 4.dp, 16.dp, 16.dp, 16.dp))
                        .background(if (msg.isUser) Color(0xFF00BCD4).copy(0.7f) else Color.White.copy(0.1f))
                        .padding(12.dp)) {
                        Text(msg.text, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF0D1F35))
            .padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom) {
            OutlinedTextField(value = input, onValueChange = { input = it },
                placeholder = { Text("Ask anything about your health…", color = Color.White.copy(0.3f), fontSize = 13.sp) },
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), maxLines = 3)
            Button(onClick = {
                if (input.isNotBlank()) {
                    dashboardViewModel.sendChatMessage(input, "AI_CHAT")
                    val reply = generateAIReply(input, disease)
                    input = ""
                    // AI reply is generated locally for demo - use dashboardViewModel to save
                    scope.launch {
                        delay(1000)
                        dashboardViewModel.sendChatMessage(reply, "AI_CHAT", false)
                    }
                }
            }, enabled = input.isNotBlank(), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BCD4),
                    contentColor = Color(0xFF001A2E)),
                contentPadding = PaddingValues(14.dp)) {
                Text("Send", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── 5.2 Doctor Connection ────────────────────────────────────────────────────
@Composable
private fun DoctorSection(dashboardViewModel: DashboardViewModel, onDoctorClick: (String) -> Unit) {
    val availableDoctors = dashboardViewModel.availableDoctors
    
    LazyColumn(modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF00BCD4).copy(0.12f))) {
                Column(Modifier.padding(18.dp)) {
                    Text("👨‍⚕️ Available Doctors", color = Color(0xFF00BCD4),
                        fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Connect with doctors who can help manage your condition. Your doctor will receive your full dashboard data — vitals, symptom history, and medicine adherence.",
                        color = Color.White.copy(0.75f), fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
        
        if (availableDoctors.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("👨‍⚕️", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("No Doctors Available", color = Color.White, 
                            fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Doctors registered on the Healthora platform will appear here.",
                            color = Color.White.copy(0.6f), fontSize = 13.sp, 
                            textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            items(availableDoctors, key = { it.uid }) { doctor ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(50.dp).clip(CircleShape)
                            .background(Color(0xFF00BCD4).copy(0.2f)),
                            contentAlignment = Alignment.Center) { 
                            Text("👨‍⚕️", fontSize = 24.sp) 
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(doctor.fullName, color = Color.White, 
                                fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text("${doctor.specialization} · ${doctor.yearsOfExperience} years experience", 
                                color = Color.White.copy(0.55f), fontSize = 12.sp)
                            Text("📧 ${doctor.email}", color = Color.White.copy(0.45f), fontSize = 11.sp)
                        }
                        Button(onClick = { 
                            try {
                                println("DEBUG: Connect button clicked for doctor: ${doctor.fullName} (ID: ${doctor.uid})")
                                // Connect with doctor and open chat
                                dashboardViewModel.sendMessageToDoctor(doctor.uid, "Hello, I'd like to connect with you.")
                                onDoctorClick(doctor.uid) // Open chat screen
                                println("DEBUG: Opening chat with doctor ${doctor.uid}")
                            } catch (e: Exception) {
                                println("ERROR: Failed to connect with doctor: ${e.message}")
                                e.printStackTrace()
                            }
                        }, shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BCD4).copy(0.25f),
                                contentColor = Color(0xFF00BCD4))) {
                            Text("Connect", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ── 5.3 Report Analysis ──────────────────────────────────────────────────────
@Composable
private fun ReportAnalysisSection(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel
) {
    val disease = authViewModel.profile.diseaseType.ifBlank { "General" }
    val insights = dashboardViewModel.userInsights
    LazyColumn(modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF9C27B0).copy(0.12f))) {
                Column(Modifier.padding(18.dp)) {
                    Text("📋 Personal Report Analysis", color = Color(0xFFCE93D8),
                        fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("AI analyzes your health trends, symptom patterns, and vital records to generate personalized insights.",
                        color = Color.White.copy(0.7f), fontSize = 13.sp)
                }
            }
        }
        items(insights, key = { it.id }) { insight ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))) {
                Row(Modifier.padding(14.dp)) {
                    Text(insight.emoji, fontSize = 24.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(insight.title, color = Color(0xFFCE93D8), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(insight.description, color = Color.White.copy(0.75f), fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
        }
    }
}

// ── 5.4 Customer Support ─────────────────────────────────────────────────────
@Composable
private fun CustomerSupportSection() {
    LazyColumn(modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("🎧 Customer Support", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        val topics = listOf(
            Triple("🔑", "Account Issues", "Login, password reset, account recovery"),
            Triple("📱", "App Help", "Navigation, features, how-to guides"),
            Triple("💊", "Medicine Setup", "Setting reminders, adding doctors"),
            Triple("🔒", "Privacy", "Data security, anonymity settings"),
            Triple("📞", "Talk to Agent", "Live support: Mon-Sat 9AM-6PM")
        )
        items(topics, key = { it.second }) { (emoji, title, desc) ->
            Card(modifier = Modifier.fillMaxWidth().clickable {}, shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(emoji, fontSize = 22.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(desc, color = Color.White.copy(0.5f), fontSize = 12.sp)
                        }
                    }
                    Text("›", color = Color.White.copy(0.5f), fontSize = 22.sp)
                }
            }
        }
    }
}

// ── 5.5 Emergency ─────────────────────────────────────────────────────────────
@Composable
private fun EmergencySection() {
    LazyColumn(modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            // Emergency SOS button
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFF1744).copy(0.2f))) {
                Column(modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🚨", fontSize = 52.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("EMERGENCY", color = Color(0xFFFF5252), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Tap below to send SOS to your family and contact ambulance",
                        color = Color.White.copy(0.7f), fontSize = 13.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744),
                            contentColor = Color.White)) {
                        Text("🚨 SEND EMERGENCY ALERT", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }
            }
        }
        item {
            // Ambulance contacts
            Text("📞 Emergency Contacts", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        val contacts = listOf(
            Triple("🚑", "Ambulance (National)", "108"),
            Triple("🚒", "Fire & Rescue", "101"),
            Triple("🚓", "Police", "100"),
            Triple("🏥", "Nearby Hospital", "+91 98765 43210"),
            Triple("👨‍⚕️", "My Doctor", "+91 98765 11111")
        )
        items(contacts, key = { it.second }) { (emoji, label, number) ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(emoji, fontSize = 22.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(label, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            Text(number, color = Color(0xFF00BCD4), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(onClick = {}, shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252).copy(0.2f),
                            contentColor = Color(0xFFFF5252))) {
                        Text("📞 Call", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ── 5.6 Doctor Chat Screen ─────────────────────────────────────────────────────
@Composable
private fun DoctorChatScreen(
    doctorId: String,
    dashboardViewModel: DashboardViewModel,
    onBack: () -> Unit
) {
    val allDoctorMessages by dashboardViewModel.doctorMessagesFlow.collectAsStateWithLifecycle()
    val messages = allDoctorMessages.filter { it.doctorId == doctorId } // Doctor-specific messages
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val repository = remember { RealtimeDatabaseRepository() }
    
    // Get doctor info
    val availableDoctors = dashboardViewModel.availableDoctors
    val doctor = availableDoctors.find { it.uid == doctorId }
    
    LaunchedEffect(messages) {
        if (messages.isNotEmpty()) {
            scope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat Header
        Box(modifier = Modifier.fillMaxWidth()
            .background(Color(0xFF0D1F35)).padding(horizontal = 8.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }
                Box(modifier = Modifier.size(40.dp).clip(CircleShape)
                    .background(Color(0xFF00BCD4).copy(0.2f)),
                    contentAlignment = Alignment.Center) { 
                    Text("👨‍⚕️", fontSize = 20.sp) 
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text((doctor as? DoctorProfile)?.fullName ?: "Doctor", color = Color.White,
                        fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text((doctor as? DoctorProfile)?.specialization ?: "Loading...", 
                        color = Color.White.copy(0.7f), fontSize = 12.sp)
                }
            }
        }

        // Messages
        LazyColumn(state = listState, modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (messages.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(Modifier.height(100.dp))
                        Text("👨‍⚕️", fontSize = 48.sp)
                        Spacer(Modifier.height(16.dp))
                        Text("Start a conversation with ${(doctor as? DoctorProfile)?.fullName ?: "your doctor"}", 
                            color = Color.White.copy(0.7f), fontSize = 14.sp,
                            textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text("Send a message to begin the consultation", 
                            color = Color.White.copy(0.5f), fontSize = 12.sp,
                            textAlign = TextAlign.Center)
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start) {
                        if (!msg.isUser) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape)
                                .background(Color(0xFF00BCD4).copy(0.3f)),
                                contentAlignment = Alignment.Center) { Text("👨‍⚕️", fontSize = 16.sp) }
                            Spacer(Modifier.width(8.dp))
                        }
                        Box(modifier = Modifier.widthIn(max = 280.dp)
                            .clip(RoundedCornerShape(if (msg.isUser) 16.dp else 4.dp, 16.dp, 16.dp, 16.dp))
                            .background(if (msg.isUser) Color(0xFF00BCD4).copy(0.7f) else Color.White.copy(0.1f))
                            .padding(12.dp)) {
                            Text(msg.text, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }

        // Input Area
        Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF0D1F35))
            .padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom) {
            OutlinedTextField(value = input, onValueChange = { input = it },
                placeholder = { Text("Type your message...", color = Color.White.copy(0.3f), fontSize = 13.sp) },
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), maxLines = 3)
            Button(onClick = {
                if (input.isNotBlank()) {
                    // Save to local chat first
                    dashboardViewModel.sendChatMessage(input, "DOCTOR_CHAT", true, doctorId)
                    
                    // Also send to doctor through repository
                    scope.launch {
                        try {
                            dashboardViewModel.sendMessageToDoctor(doctorId, input)
                            println("DEBUG: Message sent to doctor successfully")
                        } catch (e: Exception) {
                            println("DEBUG: Failed to send message to doctor: ${e.message}")
                        }
                    }
                    input = ""
                }
            }, enabled = input.isNotBlank(), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BCD4),
                    contentColor = Color(0xFF001A2E)),
                contentPadding = PaddingValues(14.dp)) {
                Text("Send", fontWeight = FontWeight.Bold)
            }
        }
    }
}

package com.healthora.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthora.app.ui.theme.HealthoraNavy
import com.healthora.app.ui.theme.HealthoraTeal
import com.healthora.app.viewmodel.AuthViewModel
import com.healthora.app.viewmodel.DashboardViewModel

@Composable
fun PartnerScreen(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    onBack: () -> Unit
) {
    val partners = dashboardViewModel.partnerConnections
    val activePartner = partners.firstOrNull()
    
    var partnerName    by remember { mutableStateOf(activePartner?.partnerName ?: "") }
    var partnerPhone   by remember { mutableStateOf(activePartner?.partnerPhone ?: "") }
    var partnerRelation by remember { mutableStateOf(activePartner?.partnerRelation ?: "") }
    var alertMeds      by remember { mutableStateOf(activePartner?.alertMeds ?: true) }
    var alertEmergency by remember { mutableStateOf(activePartner?.alertEmergency ?: true) }
    var alertSymptoms  by remember { mutableStateOf(activePartner?.alertSymptoms ?: false) }
    var alertVitals    by remember { mutableStateOf(activePartner?.alertVitals ?: false) }
    var savedPartner   by remember { mutableStateOf(activePartner != null) }

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF001A0E), Color(0xFF0A2D35))))) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

            // Header
            Box(modifier = Modifier.fillMaxWidth()
                .background(Color(0xFF0D1F1A)).padding(horizontal = 8.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                    Column {
                        Text("👨‍👩‍👧 Partner Connection", color = Color.White,
                            fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Share health monitoring with family", color = Color.White.copy(0.5f), fontSize = 12.sp)
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {

                // ── What partner sees card ────────────────────────────
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50).copy(0.12f))) {
                    Column(Modifier.padding(18.dp)) {
                        Text("✅ What your partner can do:", color = Color(0xFF81C784),
                            fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(10.dp))
                        listOf(
                            "💊 Receive medicine reminder notifications",
                            "🚨 Get emergency alerts instantly",
                            "📊 Monitor your health vitals (optional)",
                            "📋 View symptom logs (optional)",
                            "💬 Add medicine reminders for you"
                        ).forEach { item ->
                            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(item, color = Color.White.copy(0.8f), fontSize = 13.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Connect Form ──────────────────────────────────────
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))) {
                    Column(Modifier.padding(20.dp)) {
                        Text("🔗 Connect a Partner", color = HealthoraTeal,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(value = partnerName, onValueChange = { partnerName = it },
                            label = { Text("Partner's Name", color = Color.White.copy(0.6f)) },
                            singleLine = true, shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = partnerPhone, onValueChange = { partnerPhone = it },
                            label = { Text("Phone Number", color = Color.White.copy(0.6f)) },
                            singleLine = true, shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))

                        // Relation chips
                        Text("Relationship", color = Color.White.copy(0.6f), fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Spouse", "Parent", "Child", "Caregiver").forEach { rel ->
                                Box(modifier = Modifier.clip(RoundedCornerShape(20.dp))
                                    .background(if (partnerRelation == rel) Color(0xFF4CAF50).copy(0.4f)
                                                else Color.White.copy(0.1f))
                                    .clickable { partnerRelation = rel }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(rel, color = if (partnerRelation == rel) Color.White
                                                      else Color.White.copy(0.6f), fontSize = 13.sp)
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Button(onClick = {
                            if (partnerName.isNotBlank()) {
                                dashboardViewModel.connectPartner(partnerName, partnerPhone, partnerRelation)
                                savedPartner = true
                            }
                        }, modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            enabled = partnerName.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (savedPartner) Color(0xFF00C853) else Color(0xFF4CAF50),
                                contentColor   = Color.White)) {
                            Text(if (savedPartner) "✅ Partner Connected!" else "Send Invitation",
                                fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Alert Settings ────────────────────────────────────
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))) {
                    Column(Modifier.padding(20.dp)) {
                        Text("🔔 Alert Settings", color = HealthoraTeal,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Choose what alerts your partner receives",
                            color = Color.White.copy(0.5f), fontSize = 12.sp)
                        Spacer(Modifier.height(14.dp))

                        AlertToggle("💊 Medicine Reminders", "When you miss taking a dose",
                            alertMeds) { 
                                alertMeds = it
                                activePartner?.let { p ->
                                    dashboardViewModel.updatePartnerAlertSettings(p.id, alertMeds, alertEmergency, alertSymptoms, alertVitals)
                                }
                            }
                        AlertToggle("🚨 Emergency Alerts", "When SOS is triggered",
                            alertEmergency) { 
                                alertEmergency = it
                                activePartner?.let { p ->
                                    dashboardViewModel.updatePartnerAlertSettings(p.id, alertMeds, alertEmergency, alertSymptoms, alertVitals)
                                }
                            }
                        AlertToggle("📋 Symptom Logs", "When you log high pain/stress",
                            alertSymptoms) { 
                                alertSymptoms = it
                                activePartner?.let { p ->
                                    dashboardViewModel.updatePartnerAlertSettings(p.id, alertMeds, alertEmergency, alertSymptoms, alertVitals)
                                }
                            }
                        AlertToggle("📊 Vitals Update", "When abnormal vitals detected",
                            alertVitals) { 
                                alertVitals = it
                                activePartner?.let { p ->
                                    dashboardViewModel.updatePartnerAlertSettings(p.id, alertMeds, alertEmergency, alertSymptoms, alertVitals)
                                }
                            }
                    }
                }

                // ── Connected partner display ─────────────────────────
                if (savedPartner && activePartner != null) {
                    Spacer(Modifier.height(20.dp))
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50).copy(0.15f))) {
                        Row(modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(52.dp).clip(CircleShape)
                                .background(Color(0xFF4CAF50).copy(0.25f)),
                                contentAlignment = Alignment.Center) { Text("👤", fontSize = 26.sp) }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(activePartner.partnerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                if (activePartner.partnerRelation.isNotBlank())
                                    Text(activePartner.partnerRelation, color = Color.White.copy(0.55f), fontSize = 13.sp)
                                if (activePartner.partnerPhone.isNotBlank())
                                    Text(activePartner.partnerPhone, color = HealthoraTeal, fontSize = 13.sp)
                            }
                            Box(modifier = Modifier.clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF4CAF50).copy(0.25f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)) {
                                Text("🟢 Active", color = Color(0xFF81C784), fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Family health summary ─────────────────────────────
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.06f))) {
                    Column(Modifier.padding(18.dp)) {
                        Text("📊 What Partner Will See", color = Color.White.copy(0.7f),
                            fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Spacer(Modifier.height(12.dp))
                        val patient = authViewModel.profile.name.ifBlank { "Patient" }
                        SummaryRow("👤 Name",      patient)
                        SummaryRow("🩺 Condition", authViewModel.profile.diseaseType.ifBlank { "—" })
                        SummaryRow("💊 Medicines", "${dashboardViewModel.medicines.size} total · ${dashboardViewModel.takenCount} taken today")
                        SummaryRow("✅ Adherence", "${(dashboardViewModel.takenCount.toFloat() / dashboardViewModel.medicines.size.coerceAtLeast(1) * 100).toInt()}% today")
                        dashboardViewModel.latestVital?.let {
                            SummaryRow("🩸 Sugar",   "${it.sugarMgDl} mg/dL")
                            SummaryRow("❤️ BP",      "${it.bpSystolic}/${it.bpDiastolic} mmHg")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertToggle(title: String, desc: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(desc, color = Color.White.copy(0.5f), fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedThumbColor = HealthoraNavy,
                checkedTrackColor = Color(0xFF4CAF50)))
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White.copy(0.5f), fontSize = 13.sp)
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

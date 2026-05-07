package com.healthora.app.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.healthora.app.model.Medicine
import com.healthora.app.model.MedicineStatus
import com.healthora.app.ui.theme.HealthoraAccent
import com.healthora.app.ui.theme.HealthoraNavy
import com.healthora.app.ui.theme.HealthoraTeal
import com.healthora.app.viewmodel.DashboardViewModel

@Composable
fun MedicineScreen(viewModel: DashboardViewModel) {
    var showAddDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(HealthoraNavy, Color(0xFF0A2D47))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // ── Header ────────────────────────────────────────────────
            Text("💊 Medicine Reminders", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Track your daily medications", color = Color.White.copy(0.5f), fontSize = 13.sp)

            Spacer(Modifier.height(16.dp))

            // ── Summary strip ─────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(0.07f))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MedStat("✅", "${viewModel.takenCount}",   "Taken",   Color(0xFF00C853))
                MedStat("❌", "${viewModel.missedCount}",  "Missed",  Color(0xFFFF5252))
                MedStat("⏰", "${viewModel.pendingCount}", "Pending", Color(0xFFFFAB40))
                MedStat("💊", "${viewModel.medicines.size}", "Total", HealthoraTeal)
            }

            Spacer(Modifier.height(20.dp))

            // ── List ──────────────────────────────────────────────────
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.medicines, key = { it.id }) { med ->
                    MedicineCard(
                        medicine   = med,
                        onTaken    = { viewModel.markTaken(med.id) },
                        onMissed   = { viewModel.markMissed(med.id) },
                        onDelete   = { viewModel.deleteMedicine(med.id) }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }  // FAB clearance
            }
        }

        // ── FAB ───────────────────────────────────────────────────────
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = HealthoraTeal,
            contentColor   = HealthoraNavy
        ) {
            Text("+", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }

    // ── Add Medicine Dialog ───────────────────────────────────────────
    if (showAddDialog) {
        AddMedicineDialog(
            onDismiss = { showAddDialog = false },
            onAdd     = { name, dose, time ->
                viewModel.addMedicine(name, dose, time)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun MedicineCard(
    medicine: Medicine,
    onTaken:  () -> Unit,
    onMissed: () -> Unit,
    onDelete: () -> Unit
) {
    val (statusColor, statusLabel, statusEmoji) = when (medicine.status) {
        MedicineStatus.TAKEN   -> Triple(Color(0xFF00C853), "Taken",   "✅")
        MedicineStatus.MISSED  -> Triple(Color(0xFFFF5252), "Missed",  "❌")
        MedicineStatus.PENDING -> Triple(Color(0xFFFFAB40), "Pending", "⏰")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(18.dp),
        colors   = CardDefaults.cardColors(containerColor = Color.White.copy(0.08f))
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(0.18f)),
                        contentAlignment = Alignment.Center
                    ) { Text("💊", fontSize = 22.sp) }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(medicine.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text("${medicine.dose}  ·  ${medicine.timeLabel}", color = Color.White.copy(0.55f), fontSize = 13.sp)
                    }
                }
                // Status badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(statusColor.copy(0.18f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("$statusEmoji $statusLabel", color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            AnimatedVisibility(
                visible = medicine.status == MedicineStatus.PENDING,
                enter   = fadeIn(),
                exit    = fadeOut()
            ) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onTaken,
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853).copy(0.2f),
                            contentColor = Color(0xFF00C853))
                    ) { Text("✅ Mark Taken", fontSize = 13.sp) }
                    Button(
                        onClick = onMissed,
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252).copy(0.2f),
                            contentColor = Color(0xFFFF5252))
                    ) { Text("❌ Missed", fontSize = 13.sp) }
                }
            }

            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onDelete) {
                Text("Remove", color = Color.White.copy(0.3f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun MedStat(emoji: String, count: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 18.sp)
        Text(count, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(0.5f), fontSize = 11.sp)
    }
}

@Composable
private fun AddMedicineDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var dose by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = Color(0xFF0D2035),
        title = { Text("Add Medicine", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniField("Medicine Name", name) { name = it }
                MiniField("Dose (e.g. 500mg)", dose) { dose = it }
                MiniField("Time (e.g. 8:00 AM)", time) { time = it }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, dose, time) },
                enabled = name.isNotBlank(),
                colors  = ButtonDefaults.buttonColors(containerColor = HealthoraTeal, contentColor = HealthoraNavy)
            ) { Text("Add", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.White.copy(0.6f)) }
        }
    )
}

@Composable
private fun MiniField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.White.copy(0.6f), fontSize = 13.sp) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

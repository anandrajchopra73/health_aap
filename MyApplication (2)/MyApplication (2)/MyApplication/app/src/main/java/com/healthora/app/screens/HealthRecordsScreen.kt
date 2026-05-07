package com.healthora.app.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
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
import com.healthora.app.components.HealthChart
import com.healthora.app.model.VitalRecord
import com.healthora.app.ui.theme.HealthoraMint
import com.healthora.app.ui.theme.HealthoraNavy
import com.healthora.app.ui.theme.HealthoraTeal
import com.healthora.app.viewmodel.DashboardViewModel

@Composable
fun HealthRecordsScreen(viewModel: DashboardViewModel) {
    var addSuccess by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(HealthoraNavy, Color(0xFF0A2D47))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // ── Header ────────────────────────────────────────────────
            Text("📊 Health Records", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Track sugar, BP, and heart rate", color = Color.White.copy(0.5f), fontSize = 13.sp)

            Spacer(Modifier.height(20.dp))

            // ── Latest Readings ───────────────────────────────────────
            val latest = viewModel.latestVital
            if (latest != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VitalCard("🩸 Sugar",    "${latest.sugarMgDl} mg/dL",
                        rangeTip(latest.sugarMgDl, 70, 100),  Color(0xFFFF7043), Modifier.weight(1f))
                    VitalCard("❤️ BP",
                        "${latest.bpSystolic}/${latest.bpDiastolic} mmHg",
                        rangeTip(latest.bpSystolic, 90, 120), Color(0xFFE91E8C), Modifier.weight(1f))
                    VitalCard("💓 Heart Rate", "${latest.heartRateBpm} bpm",
                        rangeTip(latest.heartRateBpm, 60, 100), Color(0xFF42A5F5), Modifier.weight(1f))
                }
                Spacer(Modifier.height(20.dp))
            }

            // ── Charts ────────────────────────────────────────────────
            val last7 = viewModel.vitalRecords.takeLast(7)
            val dateLabels = last7.map { it.date.take(5) }  // "05 Mar" -> "05 Ma" abbreviation

            ChartSection(
                title  = "🩸 Blood Sugar (mg/dL)",
                values = last7.map { it.sugarMgDl.toFloat() },
                color  = Color(0xFFFF7043),
                labels = dateLabels
            )
            Spacer(Modifier.height(20.dp))
            ChartSection(
                title  = "❤️ Blood Pressure – Systolic (mmHg)",
                values = last7.map { it.bpSystolic.toFloat() },
                color  = Color(0xFFE91E8C),
                labels = dateLabels
            )
            Spacer(Modifier.height(20.dp))
            ChartSection(
                title  = "💓 Heart Rate (bpm)",
                values = last7.map { it.heartRateBpm.toFloat() },
                color  = Color(0xFF42A5F5),
                labels = dateLabels
            )

            Spacer(Modifier.height(28.dp))

            // ── Add Record Form ───────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(20.dp),
                colors   = CardDefaults.cardColors(containerColor = Color.White.copy(0.08f))
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("➕ Add New Record", color = HealthoraTeal, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("Today: ${viewModel.today()}", color = Color.White.copy(0.4f), fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        VitalInput("Sugar (mg/dL)", viewModel.inputSugar.value,
                            { viewModel.inputSugar.value = it }, Modifier.weight(1f))
                        VitalInput("Heart Rate", viewModel.inputHeartRate.value,
                            { viewModel.inputHeartRate.value = it }, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        VitalInput("Systolic BP", viewModel.inputBpSystolic.value,
                            { viewModel.inputBpSystolic.value = it }, Modifier.weight(1f))
                        VitalInput("Diastolic BP", viewModel.inputBpDiastolic.value,
                            { viewModel.inputBpDiastolic.value = it }, Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            viewModel.addVitalRecord()
                            addSuccess = true
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape    = RoundedCornerShape(14.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = if (addSuccess) Color(0xFF00C853) else HealthoraTeal,
                            contentColor   = HealthoraNavy
                        )
                    ) {
                        Text(
                            if (addSuccess) "✅ Record Added!" else "Save Record",
                            fontWeight = FontWeight.Bold, fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Record History Table ──────────────────────────────────
            Text("📋 Record History", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            viewModel.vitalRecords.reversed().forEach { record ->
                RecordRow(record)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ChartSection(title: String, values: List<Float>, color: Color, labels: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(18.dp),
        colors   = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = HealthoraMint, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            if (values.isNotEmpty()) {
                HealthChart(
                    values    = values,
                    barColor  = color,
                    labels    = labels,
                    chartHeight = 130.dp
                )
            } else {
                Text("No data yet", color = Color.White.copy(0.3f), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun VitalCard(title: String, value: String, tip: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = color.copy(0.12f))
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(tip, color = color.copy(0.7f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun VitalInput(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value         = value,
        onValueChange = onChange,
        label         = { Text(label, color = Color.White.copy(0.6f), fontSize = 12.sp) },
        singleLine    = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape         = RoundedCornerShape(12.dp),
        modifier      = modifier
    )
}

@Composable
private fun RecordRow(record: VitalRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = Color.White.copy(0.06f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(record.date, color = HealthoraTeal, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(80.dp))
            Text("🩸 ${record.sugarMgDl}", color = Color(0xFFFF7043), fontSize = 12.sp)
            Text("❤️ ${record.bpSystolic}/${record.bpDiastolic}", color = Color(0xFFE91E8C), fontSize = 12.sp)
            Text("💓 ${record.heartRateBpm}", color = Color(0xFF42A5F5), fontSize = 12.sp)
        }
    }
}

private fun rangeTip(value: Int, low: Int, high: Int): String = when {
    value < low  -> "Below normal"
    value > high -> "Above normal"
    else         -> "Normal range"
}

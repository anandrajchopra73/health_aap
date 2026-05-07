package com.healthora.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthora.app.model.SymptomLog
import com.healthora.app.ui.theme.HealthoraAccent
import com.healthora.app.ui.theme.HealthoraMint
import com.healthora.app.ui.theme.HealthoraNavy
import com.healthora.app.ui.theme.HealthoraTeal
import com.healthora.app.viewmodel.DashboardViewModel

private val MOODS = listOf("😄 Happy", "😐 Neutral", "😢 Sad", "😰 Anxious", "😴 Tired", "😤 Stressed")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SymptomLogScreen(viewModel: DashboardViewModel) {
    var savedToday by remember { mutableStateOf(false) }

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
            Text("📋 Daily Symptom Log", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Record how you feel today", color = Color.White.copy(0.5f), fontSize = 13.sp)

            Spacer(Modifier.height(20.dp))

            // ── Today's Form ──────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(20.dp),
                colors   = CardDefaults.cardColors(containerColor = Color.White.copy(0.08f))
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Today's Check-in", color = HealthoraTeal, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)

                    Spacer(Modifier.height(16.dp))

                    // Mood selector
                    Text("How's your mood?", color = Color.White.copy(0.8f), fontSize = 14.sp)
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(8.dp)
                    ) {
                        MOODS.forEach { mood ->
                            val cleanMood = mood.substringAfter(" ")
                            val selected  = viewModel.todayMood.value == cleanMood
                            FilterChip(
                                selected = selected,
                                onClick  = { viewModel.todayMood.value = cleanMood },
                                label    = { Text(mood, fontSize = 12.sp) },
                                colors   = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HealthoraTeal,
                                    selectedLabelColor     = HealthoraNavy,
                                    containerColor         = Color.White.copy(0.1f),
                                    labelColor             = Color.White
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Sliders
                    SymptomSlider(
                        label    = "🤕 Pain Level",
                        value    = viewModel.todayPain.value,
                        color    = Color(0xFFFF5252),
                        onChange = { viewModel.todayPain.value = it }
                    )
                    Spacer(Modifier.height(12.dp))
                    SymptomSlider(
                        label    = "😰 Stress Level",
                        value    = viewModel.todayStress.value,
                        color    = Color(0xFFFF7043),
                        onChange = { viewModel.todayStress.value = it }
                    )
                    Spacer(Modifier.height(12.dp))
                    SymptomSlider(
                        label    = "⚡ Energy Level",
                        value    = viewModel.todayEnergy.value,
                        color    = Color(0xFF66BB6A),
                        onChange = { viewModel.todayEnergy.value = it }
                    )

                    Spacer(Modifier.height(18.dp))

                    // Free-text field
                    OutlinedTextField(
                        value         = viewModel.todayFeelText.value,
                        onValueChange = { viewModel.todayFeelText.value = it },
                        label         = { Text("Describe how you feel", color = Color.White.copy(0.6f)) },
                        placeholder   = { Text("Any symptoms, notes, or observations…",
                            color = Color.White.copy(0.3f), fontSize = 13.sp) },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(14.dp)
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            viewModel.saveTodayLog()
                            savedToday = true
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape    = RoundedCornerShape(14.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = if (savedToday) Color(0xFF00C853) else HealthoraTeal,
                            contentColor   = HealthoraNavy
                        )
                    ) {
                        Text(
                            if (savedToday) "✅ Saved!" else "💾 Save Today's Log",
                            fontWeight = FontWeight.Bold, fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── History ────────────────────────────────────────────────
            Text("📅 Log History", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))

            viewModel.symptomLogs.forEach { log ->
                SymptomLogCard(log)
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun SymptomSlider(label: String, value: Int, color: Color, onChange: (Int) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White.copy(0.8f), fontSize = 13.sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(0.2f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text("$value / 10", color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Slider(
            value        = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange   = 0f..10f,
            steps        = 9,
            colors       = SliderDefaults.colors(
                thumbColor       = color,
                activeTrackColor = color,
                inactiveTrackColor = Color.White.copy(0.15f)
            )
        )
    }
}

@Composable
private fun SymptomLogCard(log: SymptomLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(log.date, color = HealthoraTeal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(log.mood, color = Color.White.copy(0.7f), fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                MiniStat("Pain",   "${log.painLevel}/10",   Color(0xFFFF5252))
                MiniStat("Stress", "${log.stressLevel}/10", Color(0xFFFF7043))
                MiniStat("Energy", "${log.energyLevel}/10", Color(0xFF66BB6A))
            }
            if (log.feelDescription.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text("\"${log.feelDescription}\"",
                    color = Color.White.copy(0.55f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color) {
    Column {
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(label, color = Color.White.copy(0.4f), fontSize = 11.sp)
    }
}

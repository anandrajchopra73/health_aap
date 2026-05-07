package com.healthora.app.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import com.healthora.app.ui.theme.HealthoraAccent
import com.healthora.app.ui.theme.HealthoraDeepTeal
import com.healthora.app.ui.theme.HealthoraMint
import com.healthora.app.ui.theme.HealthoraNavy
import com.healthora.app.ui.theme.HealthoraTeal
import com.healthora.app.viewmodel.AuthViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private val GENDERS        = listOf("Male", "Female", "Other", "Prefer not to say")
private val DISEASE_TYPES  = listOf("Diabetes", "Heart Disease", "Cancer", "Hypertension", "Asthma", "Other")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuestionnaireScreen(
    viewModel: AuthViewModel,
    onComplete: () -> Unit,
    scope: CoroutineScope
) {
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 3
    val progress by animateFloatAsState(
        targetValue = (step + 1).toFloat() / totalSteps,
        animationSpec = tween(400),
        label = "progress"
    )

    val stepTitles = listOf(
        "Basic Information",
        "Health Background",
        "Current Symptoms"
    )
    val stepSubtitles = listOf(
        "Tell us about yourself",
        "Help us understand your condition",
        "What are you experiencing?"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(HealthoraNavy, Color(0xFF0A3D5C), Color(0xFF0D5C5C))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text("🩺", fontSize = 36.sp)
            Spacer(Modifier.height(8.dp))
            Text(stepTitles[step], color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stepSubtitles[step], color = Color.White.copy(0.65f), fontSize = 14.sp)

            Spacer(Modifier.height(20.dp))

            // Progress bar + step indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Step ${step + 1}/$totalSteps", color = HealthoraTeal, fontSize = 13.sp)
                Spacer(Modifier.width(12.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(CircleShape),
                    color = HealthoraTeal,
                    trackColor = Color.White.copy(0.15f),
                    strokeCap = StrokeCap.Round
                )
            }

            Spacer(Modifier.height(28.dp))

            // Step content card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(0.08f), RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                when (step) {
                    // ── Step 1: Basic Info ─────────────────────────────────
                    0 -> {
                        HealthoraTextField(
                            value = viewModel.profile.name,
                            onValueChange = { viewModel.updateName(it) },
                            label = "Full Name"
                        )
                        Spacer(Modifier.height(14.dp))
                        HealthoraTextField(
                            value = viewModel.profile.age,
                            onValueChange = { viewModel.updateAge(it) },
                            label = "Age",
                            keyboardType = KeyboardType.Number
                        )
                        Spacer(Modifier.height(14.dp))
                        HealthoraTextField(
                            value = viewModel.profile.weightKg,
                            onValueChange = { viewModel.updateWeight(it) },
                            label = "Weight (kg)",
                            keyboardType = KeyboardType.Decimal
                        )
                        Spacer(Modifier.height(18.dp))
                        Text("Gender", color = Color.White.copy(0.8f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GENDERS.forEach { g ->
                                val selected = viewModel.profile.gender == g
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.updateGender(g) },
                                    label = { Text(g, fontSize = 13.sp) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Default.Check, null, tint = HealthoraNavy) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = HealthoraTeal,
                                        selectedLabelColor = HealthoraNavy,
                                        containerColor = Color.White.copy(0.1f),
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // ── Step 2: Health Background ──────────────────────────
                    1 -> {
                        Text("Disease / Condition", color = Color.White.copy(0.8f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DISEASE_TYPES.forEach { d ->
                                val selected = viewModel.profile.diseaseType == d
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.updateDiseaseType(d) },
                                    label = { Text(d, fontSize = 13.sp) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Default.Check, null, tint = HealthoraNavy) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = HealthoraAccent,
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.White.copy(0.1f),
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        OutlinedTextField(
                            value = viewModel.profile.medicalHistory,
                            onValueChange = { viewModel.updateMedicalHistory(it) },
                            label = { Text("Medical History", color = Color.White.copy(0.7f)) },
                            placeholder = { Text("Previous diagnoses, surgeries, medications…", color = Color.White.copy(0.35f), fontSize = 13.sp) },
                            minLines = 4,
                            maxLines = 7,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    // ── Step 3: Current Symptoms ───────────────────────────
                    2 -> {
                        OutlinedTextField(
                            value = viewModel.profile.currentSymptoms,
                            onValueChange = { viewModel.updateSymptoms(it) },
                            label = { Text("Current Symptoms", color = Color.White.copy(0.7f)) },
                            placeholder = { Text("Describe what you're feeling – e.g. fatigue, chest pain, dizziness…", color = Color.White.copy(0.35f), fontSize = 13.sp) },
                            minLines = 6,
                            maxLines = 10,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HealthoraTeal.copy(0.12f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                "💡 The more detail you share, the better Healthora can personalize your care plan.",
                                color = HealthoraMint,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Navigation buttons
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (step > 0) {
                    Button(
                        onClick = { step-- },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(0.12f),
                            contentColor = Color.White
                        )
                    ) {
                        Text("← Back", fontWeight = FontWeight.SemiBold)
                    }
                }
                Button(
                    onClick = {
                        if (step < totalSteps - 1) step++
                        else {
                            // Save profile data when completing the questionnaire
                            scope.launch {
                                viewModel.saveUserProfile()
                                onComplete()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (step == totalSteps - 1) HealthoraAccent else HealthoraTeal,
                        contentColor = if (step == totalSteps - 1) Color.White else HealthoraNavy
                    )
                ) {
                    Text(
                        if (step == totalSteps - 1) "Submit ✓" else "Next →",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun HealthoraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.White.copy(0.7f)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    )
}

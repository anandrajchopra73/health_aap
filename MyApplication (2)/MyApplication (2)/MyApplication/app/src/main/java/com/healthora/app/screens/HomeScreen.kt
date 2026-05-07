package com.healthora.app.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthora.app.R
import com.healthora.app.navigation.Routes
import com.healthora.app.ui.theme.HealthoraDeepTeal
import com.healthora.app.ui.theme.HealthoraMint
import com.healthora.app.ui.theme.HealthoraNavy
import com.healthora.app.ui.theme.HealthoraTeal
import com.healthora.app.viewmodel.AuthViewModel
import com.healthora.app.viewmodel.DashboardViewModel

@Composable
fun HomeOverviewScreen(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    onNavigateTo: (Int) -> Unit,
    onNavigateToRoute: (String) -> Unit = {}
) {
    val name        = authViewModel.profile.name.ifBlank { "Friend" }
    val disease     = authViewModel.profile.diseaseType.ifBlank { "your condition" }
    val total       = dashboardViewModel.medicines.size.coerceAtLeast(1)
    val taken       = dashboardViewModel.takenCount
    val adherence   = taken.toFloat() / total

    var animationPlayed by remember { mutableStateOf(false) }
    val animatedAdherence by animateFloatAsState(
        targetValue = if (animationPlayed) adherence else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "adherence_animation"
    )

    LaunchedEffect(Unit) {
        animationPlayed = true
    }

    val latestLog   = dashboardViewModel.latestSymptomLog
    val latestVital = dashboardViewModel.latestVital

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(HealthoraNavy, Color(0xFF0A2D47))))) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)) {

            // ── Greeting ──────────────────────────────────────────────
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Good day,", color = Color.White.copy(0.6f), fontSize = 14.sp)
                    Text("$name 👋", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Image(
                    painter = painterResource(id = R.drawable.healthora_logo),
                    contentDescription = "Healthora Logo",
                    modifier = Modifier.size(48.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(22.dp))

            // ── Adherence Ring ────────────────────────────────────────
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.08f))) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(80.dp)) {
                            drawArc(Color.White.copy(0.1f), -90f, 360f, false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round))
                            drawArc(HealthoraTeal, -90f, 360f * animatedAdherence, false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round))
                        }
                        Text("${(animatedAdherence * 100).toInt()}%", color = Color.White,
                            fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(18.dp))
                    Column {
                        Text("Today's Adherence", color = HealthoraTeal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            AdherenceStat("✅", "$taken", "Taken")
                            AdherenceStat("❌", "${dashboardViewModel.missedCount}", "Missed")
                            AdherenceStat("⏰", "${dashboardViewModel.pendingCount}", "Pending")
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Tap to manage →", color = HealthoraTeal.copy(0.8f), fontSize = 12.sp,
                            modifier = Modifier.clickable { onNavigateTo(1) })
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── Symptom + Vitals row ──────────────────────────────────
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Last symptom
                Card(modifier = Modifier.weight(1f).bounceClick { onNavigateTo(2) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.08f))) {
                    Column(Modifier.padding(14.dp)) {
                        Text("📋 Last Log", color = HealthoraMint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        if (latestLog != null) {
                            Text(latestLog.mood, color = HealthoraTeal, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Pain ${latestLog.painLevel}/10", color = Color.White.copy(0.55f), fontSize = 11.sp)
                            Text(latestLog.date, color = Color.White.copy(0.35f), fontSize = 10.sp)
                        } else Text("No logs yet", color = Color.White.copy(0.4f), fontSize = 12.sp)
                    }
                }
                // Vitals
                Card(modifier = Modifier.weight(1f).bounceClick { onNavigateTo(3) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.08f))) {
                    Column(Modifier.padding(14.dp)) {
                        Text("📊 Vitals", color = HealthoraMint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        if (latestVital != null) {
                            Text("🩸 ${latestVital.sugarMgDl} mg/dL", color = Color(0xFFFF7043), fontSize = 12.sp)
                            Text("❤️ ${latestVital.bpSystolic}/${latestVital.bpDiastolic}", color = Color(0xFFE91E8C), fontSize = 12.sp)
                            Text("💓 ${latestVital.heartRateBpm} bpm", color = Color(0xFF42A5F5), fontSize = 12.sp)
                        } else Text("No records yet", color = Color.White.copy(0.4f), fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // ── Feature Sections (Steps 3-6) ──────────────────────────
            Text("More Features", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureCard("🌟", "Insights", "Food · Yoga · Meditation", Color(0xFF9C27B0), Modifier.weight(1f)) { onNavigateToRoute(Routes.INSIGHTS) }
                FeatureCard("💬", "Community", "Anonymous safe space", Color(0xFF2196F3), Modifier.weight(1f)) { onNavigateToRoute(Routes.COMMUNITY) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureCard("📩", "Messages", "AI · Doctor · Emergency", Color(0xFF00BCD4), Modifier.weight(1f)) { onNavigateToRoute(Routes.MESSAGES) }
                FeatureCard("👨‍👩‍👧", "Partner", "Family monitoring", Color(0xFF4CAF50), Modifier.weight(1f)) { onNavigateToRoute(Routes.PARTNER) }
            }

            Spacer(Modifier.height(18.dp))

            // ── Firebase Test ───────────────────────────────────────────
            FeatureCard("🔥", "Firebase Test", "Test connection & data sync", Color(0xFFFF6B35), Modifier.fillMaxWidth()) { 
                onNavigateToRoute(Routes.FIREBASE_TEST) 
            }

            Spacer(Modifier.height(18.dp))

            // ── Quick Tips ─────────────────────────────────────────────
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = HealthoraTeal.copy(0.12f))) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("💡 Daily Tips for $disease", color = HealthoraMint,
                        fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    TipRow("💧", "Stay hydrated – aim for 8 glasses daily")
                    TipRow("🏃", "30 min of light activity improves mood")
                    TipRow("😴", "Quality sleep accelerates recovery")
                }
            }
        }
    }
}

@Composable
private fun AdherenceStat(emoji: String, count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 15.sp)
        Text(count, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(0.5f), fontSize = 9.sp)
    }
}

@Composable
private fun FeatureCard(emoji: String, title: String, subtitle: String,
                        accentColor: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.bounceClick(onClick = onClick), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = accentColor.copy(0.12f))) {
        Column(Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = accentColor.copy(0.85f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun TipRow(emoji: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(emoji, fontSize = 14.sp)
        Spacer(Modifier.width(8.dp))
        Text(text, color = Color.White.copy(0.75f), fontSize = 12.sp)
    }
}

fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f, 
        label = "bounce_scale"
    )
    
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick
        )
}

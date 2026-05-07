package com.healthora.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.healthora.app.model.FoodLog
import com.healthora.app.model.UserInsight
import com.healthora.app.model.WellnessActivity
import com.healthora.app.viewmodel.AuthViewModel
import com.healthora.app.viewmodel.DashboardViewModel

private val DISEASE_FOOD_MAP = mapOf(
    "Diabetes"     to FoodPlan(
        recommended = listOf("🥦 Broccoli", "🥬 Spinach", "🐟 Fish", "🫐 Blueberries", "🥑 Avocado", "🌾 Oats"),
        avoid       = listOf("🍬 Sugar", "🍞 White bread", "🧁 Pastries", "🥤 Soda", "🍫 Candy", "🍟 Fried food"),
        benefits    = listOf("High fiber slows glucose absorption", "Lean protein stabilises blood sugar", "Omega-3 reduces inflammation")
    ),
    "Heart Disease" to FoodPlan(
        recommended = listOf("🐟 Salmon", "🫒 Olive oil", "🥑 Avocado", "🫐 Berries", "🥗 Leafy greens", "🌰 Nuts"),
        avoid       = listOf("🧂 Salt/Sodium", "🥩 Red meat", "🧈 Butter", "🍔 Fast food", "🍗 Fried chicken", "🧃 Sugary drinks"),
        benefits    = listOf("Omega-3 lowers bad cholesterol", "Antioxidants protect arteries", "Fiber reduces heart risk")
    ),
    "Cancer"       to FoodPlan(
        recommended = listOf("🥦 Broccoli", "🫐 Blueberries", "🍅 Tomatoes", "🧄 Garlic", "🍵 Green tea", "🥜 Walnuts"),
        avoid       = listOf("🥩 Processed meat", "🍺 Alcohol", "🍟 Fried food", "🧂 Excess salt", "🍰 Sugary desserts"),
        benefits    = listOf("Cruciferous veg contain cancer-fighting sulforaphane", "Antioxidants neutralize free radicals", "Phytonutrients boost immunity")
    ),
    "Hypertension" to FoodPlan(
        recommended = listOf("🍌 Banana", "🥬 Spinach", "🐟 Fish", "🫐 Berries", "🧄 Garlic", "🥣 Oatmeal"),
        avoid       = listOf("🧂 Table salt", "🥩 Deli meats", "🧃 Energy drinks", "🍔 Burgers", "🧁 Baked goods", "🍟 Chips"),
        benefits    = listOf("Potassium counteracts sodium effects", "Magnesium relaxes blood vessels", "DASH diet proven to lower BP")
    ),
    "Asthma"       to FoodPlan(
        recommended = listOf("🍎 Apples", "🥦 Broccoli", "🧄 Garlic", "🫚 Ginger", "🍵 Green tea", "🐟 Fish"),
        avoid       = listOf("🥜 Peanuts (if allergic)", "🧂 Preservatives", "🍺 Alcohol", "🧃 Sulfite drinks", "🌮 Takeout"),
        benefits    = listOf("Anti-inflammatory foods open airways", "Vitamin C reduces attack frequency", "Magnesium relaxes bronchial muscles")
    )
)
private val DEFAULT_FOOD = FoodPlan(
    recommended = listOf("🥦 Vegetables", "🍎 Fruits", "🐟 Fish", "🌾 Whole grains", "🥑 Healthy fats"),
    avoid       = listOf("🍬 Sugar", "🍟 Fried food", "🥩 Processed meat", "🧃 Sugary drinks"),
    benefits    = listOf("Balanced diet improves overall health", "Antioxidants strengthen immunity", "Fiber aids digestion")
)

data class FoodPlan(val recommended: List<String>, val avoid: List<String>, val benefits: List<String>)

private val WELLNESS_CONTENT = listOf(
    WellnessItem("🎵", "Morning Calm", "5-min breathing meditation", "Meditation", Color(0xFF9C27B0)),
    WellnessItem("🎵", "Sleep Sounds", "Nature sounds for deep sleep", "Meditation", Color(0xFF7B1FA2)),
    WellnessItem("🎵", "Stress Relief", "Guided mindfulness session", "Meditation", Color(0xFF6A1B9A)),
    WellnessItem("💃", "Feel-Good Moves", "10-min dance cardio routine", "Dance", Color(0xFFE91E63)),
    WellnessItem("💃", "Energy Boost", "Upbeat rhythm workout", "Dance", Color(0xFFC2185B)),
    WellnessItem("🧘", "Sun Salutation", "Classic morning yoga flow", "Yoga", Color(0xFF00BCD4)),
    WellnessItem("🧘", "Back Relief", "Gentle spinal stretch yoga", "Yoga", Color(0xFF0097A7)),
    WellnessItem("🧘", "Anxiety Yoga", "Calming poses for stress", "Yoga", Color(0xFF006064)),
    WellnessItem("🏃", "Walk & Breathe", "Outdoor mindful walking", "Exercise", Color(0xFF4CAF50)),
    WellnessItem("🏃", "Chair Exercises", "Low-impact for recovery", "Exercise", Color(0xFF388E3C))
)

data class WellnessItem(val emoji: String, val title: String, val desc: String,
                        val category: String, val color: Color)

private val WELLNESS_CATEGORIES = listOf("All", "Meditation", "Dance", "Yoga", "Exercise")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InsightsScreen(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    onBack: () -> Unit
) {
    val disease = authViewModel.profile.diseaseType
    val foodPlan = DISEASE_FOOD_MAP[disease] ?: DEFAULT_FOOD
    var selectedCategory by remember { mutableStateOf("All") }
    var foodTab by remember { mutableStateOf(0) } // 0=Recommended,1=Avoid,2=Benefits
    
    val insights = dashboardViewModel.userInsights
    val wellnessActivities = dashboardViewModel.wellnessActivities
    val foodLogs = dashboardViewModel.foodLogs

    val filtered = if (selectedCategory == "All") WELLNESS_CONTENT
    else WELLNESS_CONTENT.filter { it.category == selectedCategory }

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Color(0xFF1A0533), Color(0xFF0A2D47))))) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)) {

            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }
                Column {
                    Text("🌟 Insights & Wellness", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Tailored for $disease", color = Color.White.copy(0.5f), fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Food Recommendations ──────────────────────────────────
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.08f))) {
                Column(Modifier.padding(20.dp)) {
                    Text("🥗 Food Guide for $disease", color = Color(0xFF9C27B0),
                        fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(12.dp))

                    // Tabs
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(0.07f))) {
                        listOf("✅ Eat", "❌ Avoid", "💡 Benefits").forEachIndexed { i, label ->
                            Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                .background(if (foodTab == i) Color(0xFF9C27B0).copy(0.4f) else Color.Transparent)
                                .clickable { foodTab = i }.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center) {
                                Text(label, color = if (foodTab == i) Color.White else Color.White.copy(0.5f),
                                    fontSize = 12.sp, fontWeight = if (foodTab == i) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    val items = when (foodTab) {
                        0 -> foodPlan.recommended
                        1 -> foodPlan.avoid
                        else -> foodPlan.benefits
                    }
                    // Add food logging functionality
                    Spacer(Modifier.height(14.dp))
                    Text("📝 Recent Food Logs", color = Color.White.copy(0.7f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    foodLogs.take(3).forEach { log ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("• ${log.foodName}", color = Color.White.copy(0.6f), fontSize = 12.sp)
                            Spacer(Modifier.weight(1f))
                            Text(log.mealType, color = Color(0xFF9C27B0).copy(0.7f), fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── User Insights ──────────────────────────────────────
            Text("💡 AI Insights", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            insights.take(5).forEach { insight ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.07f))) {
                    Row(Modifier.padding(14.dp)) {
                        Text(insight.emoji, fontSize = 24.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(insight.title, color = Color(0xFF9C27B0), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(insight.description, color = Color.White.copy(0.75f), fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun WellnessCard(item: WellnessItem) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = item.color.copy(0.12f))) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))
                .background(item.color.copy(0.25f)), contentAlignment = Alignment.Center) {
                Text(item.emoji, fontSize = 26.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(item.desc,  color = Color.White.copy(0.6f), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Box(modifier = Modifier.clip(RoundedCornerShape(6.dp))
                    .background(item.color.copy(0.25f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(item.category, color = item.color, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                }
            }
            Text("▶", color = item.color.copy(0.7f), fontSize = 18.sp)
        }
    }
}

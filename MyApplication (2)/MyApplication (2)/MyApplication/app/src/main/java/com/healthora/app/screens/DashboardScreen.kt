package com.healthora.app.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.healthora.app.navigation.Routes
import com.healthora.app.ui.theme.HealthoraNavy
import com.healthora.app.ui.theme.HealthoraTeal
import com.healthora.app.viewmodel.AuthViewModel
import com.healthora.app.viewmodel.DashboardViewModel

private data class NavTab(val label: String, val emoji: String)

private val tabs = listOf(
    NavTab("Home",      "🏠"),
    NavTab("Medicines", "💊"),
    NavTab("Symptoms",  "📋"),
    NavTab("Health",    "📊")
)

@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel = viewModel(),
    navController: NavHostController
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = HealthoraNavy,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0D1B2E),
                tonalElevation = 0.dp
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick  = { selectedTab = index },
                        icon     = { Text(tab.emoji, fontSize = 22.sp) },
                        label    = {
                            Text(tab.label, fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor   = HealthoraTeal,
                            unselectedTextColor = Color.White.copy(0.45f),
                            indicatorColor      = HealthoraTeal.copy(0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> HomeOverviewScreen(
                        authViewModel      = authViewModel,
                        dashboardViewModel = dashboardViewModel,
                        onNavigateTo       = { selectedTab = it },
                        onNavigateToRoute  = { route -> navController.navigate(route) }
                     )
                1 -> MedicineScreen(dashboardViewModel)
                2 -> SymptomLogScreen(dashboardViewModel)
                3 -> HealthRecordsScreen(dashboardViewModel)
            }
        }
    }
}

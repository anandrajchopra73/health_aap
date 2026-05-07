package com.healthora.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.healthora.app.navigation.AppNavGraph
import com.healthora.app.ui.theme.HealthoraTheme
import com.healthora.app.utils.FirebaseTestHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Test Firebase connection on app start
        FirebaseTestHelper.testFirebaseConnection()
        
        setContent {
            HealthoraTheme {
                AppNavGraph()
            }
        }
    }
}
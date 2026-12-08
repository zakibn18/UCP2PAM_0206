package com.example.ternakku

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ternakku.repositori.AplikasiTernak
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.uicontroller.TernakApp
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = (application as AplikasiTernak).container.tokenManager
        val startDestination =
            if (tokenManager.isLoggedIn()) DestinasiHome.route else DestinasiLogin.route

        setContent {
            TernakKUTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TernakApp(startDestination = startDestination)
                }
            }
        }
    }
}
package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ai.GeminiVisionService
import com.example.data.repository.SecurityRepository
import com.example.ml.FaceRecognitionEngine
import com.example.service.AlertNotificationManager
import com.example.ui.MainApp
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SocBackground
import com.example.ui.viewmodel.SecurityViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: SecurityViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val faceEngine = FaceRecognitionEngine()
        val geminiService = GeminiVisionService()
        val notificationManager = AlertNotificationManager(applicationContext)
        val repository = SecurityRepository(faceEngine)

        viewModel = SecurityViewModel(
            repository = repository,
            faceEngine = faceEngine,
            geminiService = geminiService,
            notificationManager = notificationManager
        )

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SocBackground
                ) {
                    MainApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.stopSiren()
    }
}

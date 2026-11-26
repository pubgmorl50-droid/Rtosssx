package com.gorilla.durakai

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFBB86FC), background = Color(0xFF121212))) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainScreen(this)
                }
            }
        }
    }
}

@Composable
fun MainScreen(activity: ComponentActivity) {
    var status by remember { mutableStateOf("Ожидание калибровки...") }
    val projectionManager = activity.getSystemService(MediaProjectionManager::class.java)
    
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            status = "Захват экрана разрешен. Анализ..."
            val intent = Intent(activity, ScreenCaptureService::class.java).apply {
                putExtra("resultCode", result.resultCode)
                putExtra("data", result.data)
            }
            activity.startForegroundService(intent)
        } else {
            status = "Захват экрана ОТКЛОНЕН."
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("DURAK AI", fontSize = 32.sp, color = Color(0xFFBB86FC))
        Spacer(modifier = Modifier.height(20.dp))
        Text(status, color = Color.White)
        Spacer(modifier = Modifier.height(40.dp))
        
        Button(onClick = { 
            launcher.launch(projectionManager.createScreenCaptureIntent())
        }) {
            Text("Анализ экрана")
        }
    }
}

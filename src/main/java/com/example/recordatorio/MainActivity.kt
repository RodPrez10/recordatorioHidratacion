package com.example.recordatorio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import androidx.compose.ui.platform.LocalContext
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                PantallaRecordatorio()
            }
        }
    }
}

class HidratacionWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        mostrarNotificacion()
        return Result.success()
    }
	
    private fun mostrarNotificacion() {
        val channelId = "agua_channel"
        val notificationManager =
            applicationContext.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Recordatorio Agua",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(
            applicationContext,
            channelId
        )
            .setContentTitle("Recordatorio")
            .setContentText("¡Es hora de beber agua!💧🗣️")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        notificationManager.notify(1, notification)
    }
}

@Composable
fun PantallaRecordatorio() {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D47A1),
                        Color(0xFF42A5F5)  
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "💧",
                style = MaterialTheme.typography.displayLarge
            )
			Spacer(
                modifier = Modifier.height(16.dp)
            )
            Text(
                text = "Recordatorio de Hidratación",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(
                modifier = Modifier.height(12.dp)
            )
            Text(
                text = "Recibe notificaciones para beber agua durante el día.",
                color = Color.White.copy(alpha = 0.9f)
            )
            Spacer(
                modifier = Modifier.height(40.dp)
            )
            Button(
                onClick = {
                    val workRequest =
                        PeriodicWorkRequestBuilder<HidratacionWorker>(
                            15,
                            TimeUnit.MINUTES
                        ).build()

                    WorkManager
                        .getInstance(context)
                        .enqueue(workRequest)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1565C0)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            ) {
                Text(
                    text = "Activar recordatorio",
                    color = Color.White

                )
            }
        }
    }
}
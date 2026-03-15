package com.example.module4_5

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    private val _seconds = mutableStateOf(0)

    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == TimerService.BROADCAST_ACTION) {
                val seconds = intent.getIntExtra(TimerService.EXTRA_SECONDS, 0)
                Log.d("MainActivity", "Received broadcast: seconds=$seconds")
                _seconds.value = seconds
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val filter = IntentFilter(TimerService.BROADCAST_ACTION)
        registerReceiver(timerReceiver, filter, Context.RECEIVER_NOT_EXPORTED)

        setContent {
            MaterialTheme {
                TimerScreen(
                    seconds = _seconds.value,
                    onStartClick = { startTimerService() },
                    onStopClick = { stopTimerService() }
                )
            }
        }
    }

    private fun startTimerService() {
        Log.d("MainActivity", "Start button clicked")
        val intent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_START
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopTimerService() {
        Log.d("MainActivity", "Stop button clicked")
        val intent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_STOP
        }
        startService(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(timerReceiver)
    }
}

@Composable
fun TimerScreen(
    seconds: Int,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = seconds.toString(),
                fontSize = 120.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .width(200.dp)
                    .padding(bottom = 16.dp)
            ) {
                Text("Старт", fontSize = 18.sp)
            }

            Button(
                onClick = onStopClick,
                modifier = Modifier.width(200.dp)
            ) {
                Text("Стоп", fontSize = 18.sp)
            }
        }
    }
}
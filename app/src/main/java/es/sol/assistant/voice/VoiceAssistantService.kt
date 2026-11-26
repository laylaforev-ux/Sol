package es.sol.assistant.voice

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import es.sol.assistant.ui.MainActivity
import es.sol.voice.WakeWordService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class VoiceAssistantService : Service() {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive
    
    private lateinit var wakeWordService: WakeWordService
    private lateinit var notificationManager: NotificationManager
    
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundService()
        initialize()
        return START_STICKY
    }
    
    private fun initialize() {
        // Iniciar servicio de wake-word
        val wakeIntent = Intent(this, WakeWordService::class.java)
        ContextCompat.startForegroundService(this, wakeIntent)
        
        // Escuchar eventos de wake-word
        val filter = IntentFilter("es.sol.voice.WAKE_EVENT")
        registerReceiver(wakeReceiver, filter)
    }
    
    private val wakeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("event")) {
                "WAKE_DETECTED" -> {
                    // Activar modo escucha completo
                    showListeningNotification()
                    // Iniciar temporizador para escuchar comando
                    scope.launch {
                        delay(2000) // Esperar 2 segundos para comando
                        if (_isActive.value) {
                            // Aquí se activaría el reconocimiento completo
                            recognizeCommand()
                        }
                    }
                }
            }
        }
    }
    
    private fun showListeningNotification() {
        val channelId = "sol_assistant"
        val channelName = "Sol Assistant"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }
        
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Sol - Escuchando...")
            .setContentText("Diga su comando")
            .setSmallIcon(android.R.drawable.ic_menu_mypage)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        notify(2, notification)
    }
    
    private fun recognizeCommand() {
        // Aquí se integraría VoskRecognizer para transcripción completa
        // Luego LLAMAProcessor para generar respuesta
        // Finalmente TextToSpeech para responder
    }
    
    private fun startForegroundService() {
        val channelId = "sol_service"
        val channelName = "Sol Voice Assistant"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_MIN
            )
            notificationManager.createNotificationChannel(channel)
        }
        
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Sol - Asistente de Voz")
            .setContentText("Activo. Diga 'Hey Sol' para activar")
            .setSmallIcon(android.R.drawable.ic_menu_mypage)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
        
        startForeground(1, notification)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(wakeReceiver)
        _isActive.value = false
    }
}
package es.sol.voice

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
import com.github.pzalabs.openwakeword.android.OpenWakeWord
import com.github.pzalabs.openwakeword.android.VoiceActivityDetector
import com.github.pzalabs.openwakeword.android.WakeWordDetector
import com.github.pzalabs.openwakeword.android.WakeWordListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WakeWordService : Service(), WakeWordListener {

    private val scope = CoroutineScope(Dispatchers.IO)
    private var detectorJob: Job? = null
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening
    
    private lateinit var wakeWordDetector: WakeWordDetector
    private lateinit var notificationManager: NotificationManager
    
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundService()
        initializeDetector()
        startListening()
        return START_STICKY
    }
    
    private fun initializeDetector() {
        try {
            // Modelo personalizado para "Hey Sol" en español
            val modelPath = "assets/openwakeword/sol-es/sol-es.ppn"
            wakeWordDetector = WakeWordDetector.create(
                context = this,
                modelPath = modelPath,
                vadThreshold = 0.5f,
                vadMinSpeechDurationMs = 500,
                vadMinSilenceDurationMs = 300,
                sampleRate = 16000,
                bufferSizeMs = 1000
            )
            wakeWordDetector.addListener(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startListening() {
        detectorJob = scope.launch {
            _isListening.value = true
            while (isActive && wakeWordDetector.isRunning()) {
                Thread.sleep(100)
            }
        }
    }

    override fun onWakeWordDetected(wakeWord: String, score: Float) {
        if (wakeWord.equals("sol-es", ignoreCase = true) && score > 0.6f) {
            // Notificar al servicio principal para activar modo escucha
            notifyMainService("WAKE_DETECTED")
        }
    }

    override fun onNoSpeech() {
        // Nada que hacer
    }

    override fun onError(error: String) {
        // Log error
    }

    private fun startForegroundService() {
        val channelId = "sol_wake_word"
        val channelName = "Sol Wake Word Detection"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_MIN
            )
            notificationManager.createNotificationChannel(channel)
        }
        
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Sol - Escuchando...")
            .setContentText("Diga 'Hey Sol' para activar")
            .setSmallIcon(android.R.drawable.ic_menu_mypage)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
        
        startForeground(1, notification)
    }

    private fun notifyMainService(event: String) {
        val intent = Intent("es.sol.voice.WAKE_EVENT")
        intent.putExtra("event", event)
        sendBroadcast(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        detectorJob?.cancel()
        wakeWordDetector.close()
        _isListening.value = false
    }
}
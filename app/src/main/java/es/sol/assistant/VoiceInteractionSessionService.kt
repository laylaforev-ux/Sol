package es.sol.assistant

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService
import es.sol.assistant.ui.FloatingAssistantActivity
import es.sol.assistant.voice.VoiceAssistantManager

class VoiceInteractionSessionService : VoiceInteractionSessionService() {

    private val handler = Handler(Looper.getMainLooper())
    private var isBoundToVoiceInteraction = false
    
    override fun onCreateVoiceInteractionSession(): VoiceInteractionSession {
        return object : VoiceInteractionSession(this) {
            override fun onHandleAssist(intent: Intent?, assistant: VoiceInteractionSession.AssistantInfo?) {
                super.onHandleAssist(intent, assistant)
                handler.postDelayed(object : Runnable {
                    override fun run() {
                        // Abrir asistente flotante cuando se activa por gesto/botón de inicio
                        if (!isBoundToVoiceInteraction) {
                            startActivity(Intent(this@VoiceInteractionSessionService, FloatingAssistantActivity::class.java))
                            isBoundToVoiceInteraction = true
                        }
                    }
                }, 500)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isBoundToVoiceInteraction = false
    }
}
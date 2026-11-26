package es.sol.assistant

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService
import android.service.voice.VoiceInteractionSessionService.VoiceInteractionSessionCreator
import es.sol.assistant.voice.VoiceAssistantManager

class VoiceInteractionSessionService : VoiceInteractionSessionService() {

    override fun onCreateVoiceInteractionSession(): VoiceInteractionSession {
        return object : VoiceInteractionSession(this) {
            override fun onHandleAssist(intent: Intent?, assistant: VoiceInteractionSession.AssistantInfo?) {
                super.onHandleAssist(intent, assistant)
                // Aquí se puede manejar comandos desde el gesto/botón de inicio
                // Abrir el asistente flotante
                startActivity(Intent(this@VoiceInteractionSessionService, VoiceAssistantManager::class.java))
            }
        }
    }
}
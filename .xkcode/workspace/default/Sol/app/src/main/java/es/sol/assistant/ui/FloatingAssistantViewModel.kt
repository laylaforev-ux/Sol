package es.sol.assistant.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.sol.assistant.voice.VoiceAssistantManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FloatingAssistantViewModel : ViewModel() {

    private val voiceManager = VoiceAssistantManager.getInstance()
    
    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible
    
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening
    
    private val _recognizedText = MutableStateFlow("""
    val recognizedText: StateFlow<String> = _recognizedText
    
    fun showAssistant() {
        _isVisible.value = true
        startListeningMode()
    }
    
    fun hideAssistant() {
        _isVisible.value = false
        stopListeningMode()
    }
    
    private fun startListeningMode() {
        _isListening.value = true
        viewModelScope.launch {
            // Iniciar servicio de voz si no está activo
            voiceManager.startListening()
            
            // Escuchar resultados de reconocimiento
            voiceManager.listenForRecognition { text ->
                _recognizedText.value = text
            }
        }
    }
    
    private fun stopListeningMode() {
        _isListening.value = false
        voiceManager.stopListening()
    }
    
    fun onCancelClicked() {
        hideAssistant()
        voiceManager.cancelRecognition()
    }
    
    fun onSendClicked(text: String) {
        hideAssistant()
        voiceManager.processCommand(text)
    }
}
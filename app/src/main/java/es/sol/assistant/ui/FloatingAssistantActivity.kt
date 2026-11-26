package es.sol.assistant.ui

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.view.animation.RotateAnimation
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import es.sol.assistant.R
import es.sol.assistant.voice.VoiceAssistantManager

class FloatingAssistantActivity : AppCompatActivity() {

    private lateinit var viewModel: FloatingAssistantViewModel
    private lateinit var floatingAssistant: View
    private lateinit var waveContainer: View
    private lateinit var tvStatus: TextView
    private lateinit var tvPrompt: TextView
    private lateinit var btnCancel: Button
    private lateinit var btnSend: Button
    
    private val pulseAnimator = ObjectAnimator.ofFloat(this, "scaleX", 1f, 1.1f, 1f)
    private val pulseAnimatorY = ObjectAnimator.ofFloat(this, "scaleY", 1f, 1.1f, 1f)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_floating_assistant)
        
        viewModel = ViewModelProvider(this)[FloatingAssistantViewModel::class.java]
        
        setupViews()
        setupListeners()
        setupAnimations()
        setupObservers()
    }
    
    private fun setupViews() {
        floatingAssistant = findViewById(R.id.floating_assistant)
        waveContainer = findViewById(R.id.wave_container)
        tvStatus = findViewById(R.id.tv_status)
        tvPrompt = findViewById(R.id.tv_prompt)
        btnCancel = findViewById(R.id.btn_cancel)
        btnSend = findViewById(R.id.btn_send)
    }
    
    private fun setupListeners() {
        btnCancel.setOnClickListener { viewModel.onCancelClicked() }
        btnSend.setOnClickListener {
            val text = tvPrompt.text.toString()
            if (text.isNotBlank()) {
                viewModel.onSendClicked(text)
            }
        }
    }
    
    private fun setupAnimations() {
        pulseAnimator.duration = 1000
        pulseAnimator.repeatCount = Animation.INFINITE
        pulseAnimator.repeatMode = ObjectAnimator.REVERSE
        
        pulseAnimatorY.duration = 1000
        pulseAnimatorY.repeatCount = Animation.INFINITE
        pulseAnimatorY.repeatMode = ObjectAnimator.REVERSE
    }
    
    private fun setupObservers() {
        viewModel.isVisible.observe(this) { visible ->
            if (visible) {
                floatingAssistant.visibility = View.VISIBLE
                startPulseAnimation()
                // Iniciar animación de ondas en waveContainer
                startWaveAnimation()
            } else {
                floatingAssistant.visibility = View.GONE
                pulseAnimator.cancel()
                // Detener animación de ondas
                waveContainer.clearAnimation()
            }
        }
        
        viewModel.isListening.observe(this) { listening ->
            if (listening) {
                tvStatus.text = "@string/assistant_listening"
                tvStatus.setTextColor(getColor(R.color.primary))
            } else {
                tvStatus.text = "@string/assistant_prompt"
                tvStatus.setTextColor(getColor(R.color.gray_600))
            }
        }
        
        viewModel.recognizedText.observe(this) { text ->
            if (text.isNotBlank()) {
                tvPrompt.text = text
                // Aquí se podría enviar a procesamiento de comandos
                processRecognizedCommand(text)
            }
        }
    }
    
    private fun startPulseAnimation() {
        floatingAssistant.startAnimation(pulseAnimator)
    }
    
    private fun startWaveAnimation() {
        // Crear animación de ondas circulares
        val waveAnim = RotateAnimation(0f, 360f, 120f, 120f)
        waveAnim.duration = 2000
        waveAnim.repeatCount = Animation.INFINITE
        waveAnim.fillAfter = true
        waveContainer.startAnimation(waveAnim)
    }
    
    private fun processRecognizedCommand(command: String) {
        // Implementar procesamiento de comandos
        when {
            command.lowercase().contains("hora") -> {
                showResponse("La hora es ${java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)}:${java.util.Calendar.getInstance().get(java.util.Calendar.MINUTE)}")
            }
            command.lowercase().contains("clima") -> {
                showResponse("Consultando clima...")
                // Llamar a API de clima
            }
            else -> {
                showResponse("Entendido: $command")
            }
        }
    }
    
    private fun showResponse(message: String) {
        Snackbar.make(floatingAssistant, message, Snackbar.LENGTH_SHORT).show()
        // Aquí se debería cerrar el asistente después de mostrar respuesta
        viewModel.hideAssistant()
    }
    
    override fun onBackPressed() {
        viewModel.hideAssistant()
        super.onBackPressed()
    }
}
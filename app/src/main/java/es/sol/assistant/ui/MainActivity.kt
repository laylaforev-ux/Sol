package es.sol.assistant.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import es.sol.assistant.R
import es.sol.assistant.VoiceAssistantManager
import es.sol.assistant.voice.VoiceAssistantService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions: Map<String, Boolean> ->
        onPermissionsResult(permissions)
    }
    
    private lateinit var viewModel: FloatingAssistantViewModel
    private val scope = CoroutineScope(Dispatchers.IO)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        viewModel = ViewModelProvider(this)[FloatingAssistantViewModel::class.java]
        
        // Verificar si ya tenemos sesión iniciada
        if (VoiceAssistantManager.getInstance().isInitialized()) {
            // Ir directamente al asistente flotante
            startFloatingAssistant()
        } else {
            // Mostrar pantalla de bienvenida si es primera ejecución
            if (!isFirstRun()) {
                startWelcome()
            } else {
                initializeAndStart()
            }
        }
    }
    
    private fun isFirstRun(): Boolean {
        val prefs = getSharedPreferences("SolPrefs", Context.MODE_PRIVATE)
        return prefs.getBoolean("first_run", true)
    }
    
    private fun setFirstRunComplete() {
        val prefs = getSharedPreferences("SolPrefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("first_run", false).apply()
    }
    
    private fun onPermissionsResult(permissions: Map<String, Boolean>) {
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            initializeAndStart()
        } else {
            Toast.makeText(this, "@string/toast_permission_denied", Toast.LENGTH_LONG).show()
            // Seguir funcionando con funcionalidades limitadas
            startFloatingAssistant()
        }
    }
    
    private fun requestPermissions() {
        val perms = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.SYSTEM_ALERT_WINDOW
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            perms += Manifest.permission.FOREGROUND_SERVICE_SPECIAL_USE
        }
        requestPermissionLauncher.launch(perms)
    }
    
    private fun initializeAndStart() {
        scope.launch {
            if (VoiceAssistantManager.getInstance().initialize()) {
                setFirstRunComplete()
                startFloatingAssistant()
                // Iniciar servicio en primer plano
                val intent = Intent(this@MainActivity, VoiceAssistantService::class.java)
                ContextCompat.startForegroundService(this@MainActivity, intent)
            } else {
                Toast.makeText(this@MainActivity, "Error inicializando componentes de voz", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun startFloatingAssistant() {
        val intent = Intent(this, FloatingAssistantActivity::class.java)
        startActivity(intent)
        overridePendingTransition(0, 0)
    }
    
    private fun startWelcome() {
        val intent = Intent(this, WelcomeActivity::class.java)
        startActivity(intent)
        overridePendingTransition(0, 0)
    }
    
    override fun onBackPressed() {
        if (viewModel.isVisible.value) {
            viewModel.hideAssistant()
        } else {
            super.onBackPressed()
        }
    }
}
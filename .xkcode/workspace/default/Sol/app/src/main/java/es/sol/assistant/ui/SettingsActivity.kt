package es.sol.assistant.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceFragmentCompat
import es.sol.assistant.R

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings_container, SettingsFragment())
                .commit()
        }
    }
}

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)
        setupPreferenceListeners()
    }
    
    private fun setupPreferenceListeners() {
        findPreference("vosk_model")?.setOnPreferenceChangeListener { _, newValue ->
            Toast.makeText(requireContext(), "Cambiar modelo Vosk: $newValue", Toast.LENGTH_SHORT).show()
            true
        }
        
        findPreference("download_vosk")?.setOnPreferenceClickListener {
            downloadVoskModel()
            true
        }
        
        findPreference("download_llama")?.setOnPreferenceClickListener {
            downloadLlamaModel()
            true
        }
    }
    
    private fun downloadVoskModel() {
        // Implementar descarga de modelo Vosk
        // Usar OkHttp para descargar de Hugging Face
        Toast.makeText(requireContext(), "Descargando modelo Vosk...", Toast.LENGTH_SHORT).show()
    }
    
    private fun downloadLlamaModel() {
        // Implementar descarga de modelo llama.cpp GGUF
        Toast.makeText(requireContext(), "Descargando modelo llama...", Toast.LENGTH_SHORT).show()
    }
}

package es.sol.assistant.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager.widget.ViewPager
import com.google.android.material.snackbar.Snackbar
import es.sol.assistant.R

class WelcomeActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager
    private lateinit var btnNextWelcome: Button
    private lateinit var btnNextPerm: Button
    private lateinit var btnDownload: Button
    private lateinit var btnSkipDownload: Button
    
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions: Map<String, Boolean> ->
        checkAllPermissionsGranted()
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)
        
        setupViews()
        setupListeners()
        checkInitialPermissions()
    }
    
    private fun setupViews() {
        viewPager = findViewById(R.id.view_pager)
        btnNextWelcome = findViewById(R.id.btn_next_welcome)
        btnNextPerm = findViewById(R.id.btn_next_perm)
        btnDownload = findViewById(R.id.btn_download)
        btnSkipDownload = findViewById(R.id.btn_skip_download)
        
        // Setup permission checkboxes
        setupPermissionCheckboxes()
    }
    
    private fun setupPermissionCheckboxes() {
        val permissions = listOf(
            Pair(R.id.cb_microphone, Manifest.permission.RECORD_AUDIO),
            Pair(R.id.cb_contacts, Manifest.permission.READ_CONTACTS),
            Pair(R.id.cb_phone, Manifest.permission.CALL_PHONE),
            Pair(R.id.cb_overlay, Manifest.permission.SYSTEM_ALERT_WINDOW),
            Pair(R.id.cb_battery, "android.permission.FOREGROUND_SERVICE_SPECIAL_USE")
        )
        
        for ((cbId, perm) in permissions) {
            val cb = findViewById<CheckBox>(cbId)
            cb.setOnCheckedChangeListener { _, isChecked ->
                updateNextButtonState()
            }
        }
    }
    
    private fun setupListeners() {
        btnNextWelcome.setOnClickListener { viewPager.currentItem = 1 }
        btnNextPerm.setOnClickListener { requestPermissions() }
        btnDownload.setOnClickListener { downloadModels() }
        btnSkipDownload.setOnClickListener { viewPager.currentItem = 3 }
    }
    
    private fun checkInitialPermissions() {
        if (checkPermissionsGranted()) {
            viewPager.currentItem = 1
        }
    }
    
    private fun checkPermissionsGranted(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED &&
               ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun checkAllPermissionsGranted(): Boolean {
        val requiredPerms = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.SYSTEM_ALERT_WINDOW
        )
        return requiredPerms.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }
    }
    
    private fun updateNextButtonState() {
        btnNextPerm.isEnabled = checkAllPermissionsGranted()
    }
    
    private fun requestPermissions() {
        val perms = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.SYSTEM_ALERT_WINDOW
        )
        permissionLauncher.launch(perms)
    }
    
    private fun downloadModels() {
        Toast.makeText(this, "Descargando modelos...", Toast.LENGTH_SHORT).show()
        // Aquí se implementaría la descarga de modelos
        // Después de descargar, ir a siguiente slide
        viewPager.currentItem = 3
        Snackbar.make(btnDownload, "Modelos descargados!", Snackbar.LENGTH_SHORT).show()
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkAllPermissionsGranted()
        }
    }
}
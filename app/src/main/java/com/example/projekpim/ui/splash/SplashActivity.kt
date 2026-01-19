package com.example.projekpim.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.projekpim.R
import com.example.projekpim.ui.login.LoginActivity
import com.example.projekpim.ui.main.MainActivity
import com.example.projekpim.utils.PreferencesManager

class SplashActivity : AppCompatActivity() {
    private val splashDelay = 2000L // 2 detik
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        
        val preferencesManager = PreferencesManager(this)
        
        // Delay untuk menampilkan splash screen
        Handler(Looper.getMainLooper()).postDelayed({
            // Cek jika user sudah login
            if (preferencesManager.isLoggedIn()) {
                // Navigate ke MainActivity
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            } else {
                // Navigate ke LoginActivity
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            finish()
        }, splashDelay)
    }
}


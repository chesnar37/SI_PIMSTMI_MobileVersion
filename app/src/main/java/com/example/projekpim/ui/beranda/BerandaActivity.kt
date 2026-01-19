package com.example.projekpim.ui.beranda

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class BerandaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Activity ini mungkin sudah tidak digunakan karena menggunakan MainActivity dengan Fragment
        // Tapi tetap dibuat untuk kompatibilitas
        finish()
    }
}

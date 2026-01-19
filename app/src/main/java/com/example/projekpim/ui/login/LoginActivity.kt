package com.example.projekpim.ui.login

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.projekpim.R
import com.example.projekpim.databinding.ActivityLoginBinding
import com.example.projekpim.ui.main.MainActivity
import com.example.projekpim.utils.PreferencesManager
import com.google.android.material.snackbar.Snackbar

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferencesManager = PreferencesManager(this)

        // Cek jika sudah login
        if (preferencesManager.isLoggedIn()) {
            navigateToMain()
            return
        }

        // Handle logout message
        handleLogoutMessage()
        
        setupObservers()
        setupButton()
        setupDateFields()
    }

    private fun handleLogoutMessage() {
        val showLogoutMessage = intent.getBooleanExtra("show_logout_message", false)
        if (showLogoutMessage) {
            binding.cardAlert.visibility = android.view.View.VISIBLE
            // Auto-hide after 5 seconds
            Handler(Looper.getMainLooper()).postDelayed({
                binding.cardAlert.visibility = android.view.View.GONE
            }, 5000)
        }
    }

    private fun setupDateFields() {
        // Auto-focus: DD -> MM -> YYYY
        binding.etDD.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s?.length == 2) {
                    binding.etMM.requestFocus()
                }
            }
        })

        binding.etMM.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s?.length == 2) {
                    binding.etYYYY.requestFocus()
                }
            }
        })
    }

    private fun combineDateFields(): String? {
        val dd = binding.etDD.text.toString().trim()
        val mm = binding.etMM.text.toString().trim()
        val yyyy = binding.etYYYY.text.toString().trim()

        if (dd.isEmpty() || mm.isEmpty() || yyyy.isEmpty()) {
            return null
        }

        // Validate DD (01-31)
        val day = dd.toIntOrNull()
        if (day == null || day < 1 || day > 31) {
            return null
        }

        // Validate MM (01-12)
        val month = mm.toIntOrNull()
        if (month == null || month < 1 || month > 12) {
            return null
        }

        // Validate YYYY (4 digits)
        if (yyyy.length != 4) {
            return null
        }

        // Format: YYYY-MM-DD (pad with zero if needed)
        return String.format("%s-%02d-%02d", yyyy, month, day)
    }

    private fun setupButton() {
        binding.btnLogin.setOnClickListener {
            val nim = binding.etNim.text.toString().trim()
            val tglLahir = combineDateFields()

            if (nim.isEmpty()) {
                Snackbar.make(binding.root, "NIM / NIP harus diisi", Snackbar.LENGTH_LONG)
                    .setBackgroundTint(ContextCompat.getColor(this, R.color.red))
                    .setTextColor(Color.WHITE)
                    .show()
                return@setOnClickListener
            }

            if (tglLahir == null) {
                Snackbar.make(binding.root, "Tanggal lahir harus diisi dengan format yang benar (DD/MM/YYYY)", Snackbar.LENGTH_LONG)
                    .setBackgroundTint(ContextCompat.getColor(this, R.color.red))
                    .setTextColor(Color.WHITE)
                    .show()
                return@setOnClickListener
            }

            viewModel.login(nim, tglLahir)
        }
    }

    private fun parseErrorMessage(apiMessage: String?): String {
        val message = apiMessage?.lowercase() ?: return "NIM / NIP atau tanggal lahir salah"
        
        val nimKeywords = listOf(
            "nim", "nip", "tidak ditemukan", "not found", 
            "invalid nim", "tidak terdaftar", "unregistered", "salah"
        )
        val dateKeywords = listOf(
            "tanggal", "lahir", "birth", "date", 
            "tidak sesuai", "wrong date", "invalid date", "salah"
        )
        
        // Check for NIM-related errors
        if (nimKeywords.any { message.contains(it, ignoreCase = true) }) {
            return "NIM / NIP tidak ditemukan atau salah"
        }
        
        // Check for date-related errors
        if (dateKeywords.any { message.contains(it, ignoreCase = true) }) {
            return "Tanggal lahir tidak sesuai"
        }
        
        // Default message
        return "NIM / NIP atau tanggal lahir salah"
    }

    private fun setupObservers() {
        viewModel.loginResult.observe(this) { response ->
            response?.let {
                if (it.status == true && it.data != null) {
                    val user = it.data
                    android.util.Log.d("LoginActivity", "User data received - NIM: ${user.nim}, Nama: '${user.nama}', TglLahir: ${user.tglLahir}")
                    android.util.Log.d("LoginActivity", "Nama is null: ${user.nama == null}, Nama is empty: ${user.nama?.isEmpty()}")
                    val namaToSave = user.nama?.takeIf { it.isNotEmpty() } ?: ""
                    android.util.Log.d("LoginActivity", "Saving nama: '$namaToSave'")
                    preferencesManager.saveLogin(
                        nim = user.nim,
                        nama = namaToSave,
                        tanggalLahir = user.tglLahir,
                        email = "",
                        kelas = ""
                    )
                    android.util.Log.d("LoginActivity", "Saved nama to preferences: ${preferencesManager.getNama()}")
                    Snackbar.make(binding.root, "Login berhasil!", Snackbar.LENGTH_LONG)
                        .setBackgroundTint(ContextCompat.getColor(this, R.color.green))
                        .setTextColor(Color.WHITE)
                        .show()
                    // Delay sedikit sebelum navigate untuk menampilkan Snackbar
                    binding.root.postDelayed({
                        navigateToMain()
                    }, 500)
                } else {
                    Snackbar.make(binding.root, parseErrorMessage(it.message), Snackbar.LENGTH_LONG)
                        .setBackgroundTint(ContextCompat.getColor(this, R.color.red))
                        .setTextColor(Color.WHITE)
                        .show()
                }
            }
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Snackbar.make(binding.root, parseErrorMessage(it), Snackbar.LENGTH_LONG)
                    .setBackgroundTint(ContextCompat.getColor(this, R.color.red))
                    .setTextColor(Color.WHITE)
                    .show()
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.btnLogin.isEnabled = !isLoading
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}

package com.example.projekpim.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.projekpim.databinding.FragmentProfileBinding
import com.example.projekpim.ui.login.LoginActivity
import com.example.projekpim.ui.riwayat.RiwayatActivity
import com.example.projekpim.utils.PreferencesManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.lifecycle.lifecycleScope
import com.example.projekpim.data.api.RetrofitClient
import com.example.projekpim.data.repository.PimRepository
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var preferencesManager: PreferencesManager
    private val repository = PimRepository(RetrofitClient.apiService)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferencesManager = PreferencesManager(requireContext())
        
        // Set click listener on the card container
        binding.cardRiwayat.setOnClickListener {
            openRiwayatActivity()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }

    private fun loadUserData() {
        val nim = preferencesManager.getNim()?.takeIf { it.isNotEmpty() } ?: "-"
        val nama = preferencesManager.getNama()?.takeIf { it.isNotBlank() } ?: "Data tidak tersedia"
        val tanggalLahir = preferencesManager.getTanggalLahir()?.takeIf { it.isNotEmpty() } ?: "-"
        val email = preferencesManager.getEmail()?.takeIf { it.isNotEmpty() } ?: "-"
        val kelas = preferencesManager.getKelas()?.takeIf { it.isNotEmpty() } ?: "-"
        
        android.util.Log.d("ProfileFragment", "Loading user data - NIM: $nim, Nama: '$nama', TglLahir: $tanggalLahir")
        
        binding.tvNim.text = nim
        binding.tvNama.text = nama
        binding.tvTanggalLahir.text = tanggalLahir
        binding.tvEmail.text = email
        binding.tvKelas.text = kelas
        
        // Jika nama belum ada, fetch dari API
        if (nama == "Data tidak tersedia" && nim != "-") {
            fetchUserProfile(nim)
        }
    }

    private fun openRiwayatActivity() {
        val intent = Intent(requireContext(), RiwayatActivity::class.java)
        startActivity(intent)
    }

    private fun showLogoutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Konfirmasi Logout")
            .setMessage("Apakah kamu yakin ingin keluar dari aplikasi?")
            .setPositiveButton("Ya") { _, _ ->
                preferencesManager.clearSession()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun fetchUserProfile(nim: String) {
        lifecycleScope.launch {
            try {
                val response = repository.getUserProfile(nim)
                if (response.isSuccessful && response.body()?.status == true) {
                    val user = response.body()?.data
                    user?.nama?.let { nama ->
                        preferencesManager.saveLogin(
                            nim = preferencesManager.getNim() ?: "",
                            nama = nama,
                            tanggalLahir = preferencesManager.getTanggalLahir() ?: "",
                            email = preferencesManager.getEmail() ?: "",
                            kelas = preferencesManager.getKelas() ?: ""
                        )
                        binding.tvNama.text = nama
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ProfileFragment", "Error fetching user profile: ${e.message}")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}



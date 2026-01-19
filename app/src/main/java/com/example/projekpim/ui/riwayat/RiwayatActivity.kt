package com.example.projekpim.ui.riwayat

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projekpim.databinding.ActivityRiwayatBinding
import com.example.projekpim.ui.adapter.RiwayatAdapter
import com.example.projekpim.utils.PreferencesManager

class RiwayatActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRiwayatBinding
    private val viewModel: RiwayatViewModel by viewModels()
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var riwayatAdapter: RiwayatAdapter

    companion object {
        private const val TAG = "RiwayatActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRiwayatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d(TAG, "onCreate: Activity started")

        // Setup toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        preferencesManager = PreferencesManager(this)

        // Ambil NIM dari user yang sedang login
        val nim = preferencesManager.getNim()?.trim()
        val nama = preferencesManager.getNama()

        if (nim != null && nim.isNotBlank()) {
            Log.d(TAG, "onCreate: Loading riwayat for user - NIM: $nim, Nama: $nama")
            Log.d(TAG, "onCreate: Ensuring only riwayat for this user will be displayed")
            setupRecyclerView()
            setupObservers()
            viewModel.loadRiwayat(nim)
        } else {
            Log.e(TAG, "onCreate: NIM not found or empty")
            Toast.makeText(this, "Session tidak valid", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupRecyclerView() {
        Log.d(TAG, "setupRecyclerView: Initializing adapter")
        riwayatAdapter = RiwayatAdapter()
        binding.rvRiwayat.layoutManager = LinearLayoutManager(this)
        binding.rvRiwayat.adapter = riwayatAdapter
        Log.d(TAG, "setupRecyclerView: RecyclerView setup complete")
    }

    private fun setupObservers() {
        Log.d(TAG, "setupObservers: Setting up LiveData observers")

        viewModel.riwayatList.observe(this) { riwayatList ->
            Log.d(TAG, "riwayatList observer: Received ${riwayatList.size} items")

            if (riwayatList.isEmpty()) {
                Log.d(TAG, "riwayatList observer: List is empty, showing empty state")
                binding.tvEmpty.visibility = android.view.View.VISIBLE
                binding.tvEmpty.text = "Belum ada riwayat"
                binding.rvRiwayat.visibility = android.view.View.GONE
            } else {
                Log.d(TAG, "riwayatList observer: List has ${riwayatList.size} items, updating adapter")
                binding.tvEmpty.visibility = android.view.View.GONE
                binding.rvRiwayat.visibility = android.view.View.VISIBLE
                // Update list pada adapter yang sudah ada, jangan buat adapter baru
                riwayatAdapter.updateList(riwayatList)
                Log.d(TAG, "riwayatList observer: Adapter updated, itemCount: ${riwayatAdapter.itemCount}")
            }
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Log.e(TAG, "error observer: Error received: $it")
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                // Show empty state if there's an error and no data
                val currentList = viewModel.riwayatList.value
                if (currentList == null || currentList.isEmpty()) {
                    Log.d(TAG, "error observer: No data available, showing empty state")
                    binding.tvEmpty.visibility = android.view.View.VISIBLE
                    binding.tvEmpty.text = "Belum ada riwayat"
                    binding.rvRiwayat.visibility = android.view.View.GONE
                } else {
                    Log.d(TAG, "error observer: Data exists, keeping RecyclerView visible")
                }
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            Log.d(TAG, "isLoading observer: Loading state = $isLoading")
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            if (isLoading) {
                binding.rvRiwayat.visibility = android.view.View.GONE
                binding.tvEmpty.visibility = android.view.View.GONE
            } else {
                // Setelah loading selesai, tampilkan data atau empty state sesuai kondisi
                val currentList = viewModel.riwayatList.value
                if (currentList == null || currentList.isEmpty()) {
                    binding.tvEmpty.visibility = android.view.View.VISIBLE
                    binding.tvEmpty.text = "Belum ada riwayat"
                    binding.rvRiwayat.visibility = android.view.View.GONE
                } else {
                    binding.tvEmpty.visibility = android.view.View.GONE
                    binding.rvRiwayat.visibility = android.view.View.VISIBLE
                }
            }
        }
    }
}








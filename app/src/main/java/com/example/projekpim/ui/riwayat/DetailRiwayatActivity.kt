package com.example.projekpim.ui.riwayat

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projekpim.databinding.ActivityDetailRiwayatBinding
import com.example.projekpim.data.model.DetailTransaksi
import com.example.projekpim.data.model.RiwayatPeminjaman
import com.example.projekpim.ui.adapter.DetailAlatAdapter
import com.example.projekpim.utils.PeminjamanStatusHelper
import java.text.SimpleDateFormat
import java.util.Locale

class DetailRiwayatActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailRiwayatBinding
    private val viewModel: DetailRiwayatViewModel by viewModels()
    private lateinit var detailAlatAdapter: DetailAlatAdapter
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    private val displayTimeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    
    companion object {
        private const val TAG = "DetailRiwayatActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailRiwayatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        Log.d(TAG, "onCreate: Activity started")
        
        // Setup toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        
        // Ambil data dari Intent
        val noPinjam = intent.getStringExtra("no_pinjam") ?: "-"
        val tanggal = intent.getStringExtra("tanggal") ?: "-"
        val waktuPinjam = intent.getStringExtra("waktu_pinjam") ?: "-"
        val waktuKembali = intent.getStringExtra("waktu_kembali") ?: "-"
        val status = intent.getStringExtra("status") ?: "-"
        
        // Set title dengan no_pinjam
        supportActionBar?.title = "Detail Transaksi ($noPinjam)"
        
        // Setup RecyclerView
        binding.rvAlatDetail.layoutManager = LinearLayoutManager(this)
        detailAlatAdapter = DetailAlatAdapter(emptyList())
        binding.rvAlatDetail.adapter = detailAlatAdapter
        
        // Setup observers
        setupObservers()
        
        // Load data dari API jika noPinjam valid, otherwise gunakan data dari Intent
        if (noPinjam != "-" && noPinjam.isNotBlank()) {
            Log.d(TAG, "onCreate: Loading detail from API for noPinjam: $noPinjam")
            viewModel.loadDetailTransaksi(noPinjam)
        } else {
            Log.d(TAG, "onCreate: noPinjam is invalid, using legacy data from Intent")
            displayDataLegacy(noPinjam, tanggal, waktuPinjam, waktuKembali, status)
        }
    }
    
    private fun setupObservers() {
        Log.d(TAG, "setupObservers: Setting up LiveData observers")
        
        viewModel.detailTransaksi.observe(this) { detail ->
            if (detail != null) {
                Log.d(TAG, "setupObservers: Received detail data from API")
                displayData(detail)
            }
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            // Optional: handle loading state if needed
            // Log.d(TAG, "setupObservers: Loading state: $isLoading")
        }
        
        viewModel.error.observe(this) { error ->
            if (error != null) {
                Log.e(TAG, "setupObservers: Error occurred: $error")
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                
                // Fallback ke data dari Intent jika error
                val noPinjam = intent.getStringExtra("no_pinjam") ?: "-"
                val tanggal = intent.getStringExtra("tanggal") ?: "-"
                val waktuPinjam = intent.getStringExtra("waktu_pinjam") ?: "-"
                val waktuKembali = intent.getStringExtra("waktu_kembali") ?: "-"
                val status = intent.getStringExtra("status") ?: "-"
                displayDataLegacy(noPinjam, tanggal, waktuPinjam, waktuKembali, status)
            }
        }
    }
    
    private fun displayData(detail: DetailTransaksi) {
        Log.d(TAG, "displayData: Displaying data from API")
        
        // Status Peminjaman
        // Buat objek RiwayatPeminjaman dari DetailTransaksi untuk calculateStatus
        val riwayatForStatus = RiwayatPeminjaman(
            no_pinjam = detail.no_pinjam,
            tanggal = detail.tanggal,
            waktu_pinjam = detail.waktu_pinjam,
            waktu_kembali = detail.waktu_kembali,
            status = detail.status
        )
        val status = PeminjamanStatusHelper.calculateStatus(riwayatForStatus)
        binding.tvStatusDetail.text = status
        binding.tvStatusDetail.setTextColor(PeminjamanStatusHelper.getStatusTextColor(status))
        binding.cardStatusDetail.setCardBackgroundColor(PeminjamanStatusHelper.getStatusBackgroundColor(status))
        
        // Batas Waktu - waktu_kembali dari database adalah format TIME (HH:mm:ss)
        try {
            val waktuKembali = detail.waktu_kembali
            if (waktuKembali != null && waktuKembali != "-" && waktuKembali != "null" && waktuKembali.isNotEmpty()) {
                // Parse waktu dalam format HH:mm:ss
                val waktuKembaliTime = timeFormat.parse(waktuKembali)
                if (waktuKembaliTime != null) {
                    val jamKembali = displayTimeFormat.format(waktuKembaliTime)
                    binding.tvBatasWaktuJam.text = "$jamKembali WIB"
                } else {
                    binding.tvBatasWaktuJam.text = "-"
                }
                
                // Untuk tanggal, gunakan tanggal dari detail.tanggal
                val tanggal = detail.tanggal
                if (tanggal != null && tanggal != "-" && tanggal != "null" && tanggal.isNotEmpty()) {
                    val tanggalDate = dateFormat.parse(tanggal)
                    if (tanggalDate != null) {
                        binding.tvBatasWaktuTanggal.text = displayDateFormat.format(tanggalDate)
                    } else {
                        binding.tvBatasWaktuTanggal.text = tanggal
                    }
                } else {
                    binding.tvBatasWaktuTanggal.text = "-"
                }
            } else {
                binding.tvBatasWaktuTanggal.text = "-"
                binding.tvBatasWaktuJam.text = "-"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing batas waktu: ${e.message}")
            binding.tvBatasWaktuTanggal.text = "-"
            binding.tvBatasWaktuJam.text = "-"
        }
        
        // Waktu Transaksi
        try {
            val tanggal = detail.tanggal
            if (tanggal != null && tanggal != "-" && tanggal != "null" && tanggal.isNotEmpty()) {
                val tanggalDate = dateFormat.parse(tanggal)
                if (tanggalDate != null) {
                    binding.tvTglPinjam.text = displayDateFormat.format(tanggalDate)
                } else {
                    binding.tvTglPinjam.text = tanggal
                }
            } else {
                binding.tvTglPinjam.text = "-"
            }
            
            val waktuPinjam = detail.waktu_pinjam
            if (waktuPinjam != null && waktuPinjam != "-" && waktuPinjam != "null" && waktuPinjam.isNotEmpty()) {
                // Parse waktu dalam format HH:mm:ss
                val waktuPinjamTime = timeFormat.parse(waktuPinjam)
                if (waktuPinjamTime != null) {
                    binding.tvWaktuRencanaAmbil.text = "${displayTimeFormat.format(waktuPinjamTime)} WIB"
                } else {
                    binding.tvWaktuRencanaAmbil.text = waktuPinjam
                }
            } else {
                binding.tvWaktuRencanaAmbil.text = "-"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing waktu transaksi: ${e.message}")
            binding.tvTglPinjam.text = "-"
            binding.tvWaktuRencanaAmbil.text = "-"
        }
        
        // Admin Verifikasi
        binding.tvAdminNama.text = detail.admin_nama ?: "-"
        binding.tvAdminNip.text = detail.nip ?: "-"
        
        // Informasi Dasar
        binding.tvNimDetail.text = detail.nim ?: "-"
        binding.tvNamaPeminjamDetail.text = detail.nama_peminjam ?: "-"
        
        // Tujuan Peminjaman
        binding.tvMataKuliahDetail.text = detail.mata_kuliah ?: "-"
        binding.tvDosenPengampuDetail.text = detail.dosen_pengampu ?: "-"
        
        // Alat yang Dipinjam
        val tools = detail.tools
        if (tools != null && tools.isNotEmpty()) {
            Log.d(TAG, "displayData: Found ${tools.size} tools")
            binding.rvAlatDetail.visibility = android.view.View.VISIBLE
            binding.tvNoAlat.visibility = android.view.View.GONE
            detailAlatAdapter = DetailAlatAdapter(tools)
            binding.rvAlatDetail.adapter = detailAlatAdapter
        } else {
            Log.d(TAG, "displayData: No tools found")
            binding.rvAlatDetail.visibility = android.view.View.GONE
            binding.tvNoAlat.visibility = android.view.View.VISIBLE
            binding.tvNoAlat.text = "Data alat tidak tersedia"
        }
    }
    
    private fun displayDataLegacy(
        noPinjam: String,
        tanggal: String,
        waktuPinjam: String,
        waktuKembali: String,
        status: String
    ) {
        Log.d(TAG, "displayDataLegacy: Displaying data from Intent")
        
        // Status Peminjaman
        binding.tvStatusDetail.text = status
        binding.tvStatusDetail.setTextColor(PeminjamanStatusHelper.getStatusTextColor(status))
        binding.cardStatusDetail.setCardBackgroundColor(PeminjamanStatusHelper.getStatusBackgroundColor(status))
        
        // Batas Waktu
        try {
            if (waktuKembali != "-" && waktuKembali != "null" && waktuKembali.isNotEmpty()) {
                val waktuKembaliDate = dateTimeFormat.parse(waktuKembali)
                if (waktuKembaliDate != null) {
                    val jamKembali = displayTimeFormat.format(waktuKembaliDate)
                    // Parse tanggal dari waktu_kembali
                    val tanggalKembaliStr = dateFormat.format(waktuKembaliDate)
                    val tanggalKembaliDate = dateFormat.parse(tanggalKembaliStr)
                    if (tanggalKembaliDate != null) {
                        binding.tvBatasWaktuTanggal.text = displayDateFormat.format(tanggalKembaliDate)
                    } else {
                        binding.tvBatasWaktuTanggal.text = tanggalKembaliStr
                    }
                    binding.tvBatasWaktuJam.text = "$jamKembali WIB"
                } else {
                    binding.tvBatasWaktuTanggal.text = "-"
                    binding.tvBatasWaktuJam.text = "-"
                }
            } else {
                binding.tvBatasWaktuTanggal.text = "-"
                binding.tvBatasWaktuJam.text = "-"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing batas waktu: ${e.message}")
            binding.tvBatasWaktuTanggal.text = "-"
            binding.tvBatasWaktuJam.text = "-"
        }
        
        // Waktu Transaksi
        try {
            if (tanggal != "-" && tanggal != "null" && tanggal.isNotEmpty()) {
                val tanggalDate = dateFormat.parse(tanggal)
                if (tanggalDate != null) {
                    binding.tvTglPinjam.text = displayDateFormat.format(tanggalDate)
                } else {
                    binding.tvTglPinjam.text = tanggal
                }
            } else {
                binding.tvTglPinjam.text = "-"
            }
            
            if (waktuPinjam != "-" && waktuPinjam != "null" && waktuPinjam.isNotEmpty()) {
                val waktuPinjamDate = dateTimeFormat.parse(waktuPinjam)
                if (waktuPinjamDate != null) {
                    binding.tvWaktuRencanaAmbil.text = "${displayTimeFormat.format(waktuPinjamDate)} WIB"
                } else {
                    binding.tvWaktuRencanaAmbil.text = waktuPinjam
                }
            } else {
                binding.tvWaktuRencanaAmbil.text = "-"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing waktu transaksi: ${e.message}")
            binding.tvTglPinjam.text = "-"
            binding.tvWaktuRencanaAmbil.text = "-"
        }
        
        // Admin Verifikasi - Data ini mungkin tidak ada di response, tampilkan placeholder
        binding.tvAdminNama.text = "-"
        binding.tvAdminNip.text = "-"
        
        // Informasi Dasar - Ambil dari PreferencesManager jika perlu
        // Untuk sekarang, tampilkan placeholder karena data tidak ada di Intent
        binding.tvNimDetail.text = "-"
        binding.tvNamaPeminjamDetail.text = "-"
        
        // Tujuan Peminjaman
        binding.tvMataKuliahDetail.text = "-"
        binding.tvDosenPengampuDetail.text = "-"
        
        // Alat yang Dipinjam - Data ini mungkin tidak ada di response
        // Tampilkan placeholder atau kosongkan RecyclerView
        binding.rvAlatDetail.visibility = android.view.View.GONE
        binding.tvNoAlat.visibility = android.view.View.VISIBLE
        binding.tvNoAlat.text = "Data alat tidak tersedia"
    }
}


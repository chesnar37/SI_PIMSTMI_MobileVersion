package com.example.projekpim.ui.peminjaman

import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projekpim.PimApplication
import com.example.projekpim.R
import com.example.projekpim.data.model.PeminjamanRequest
import com.example.projekpim.data.model.PeminjamanTool
import com.example.projekpim.data.model.Tool
import com.example.projekpim.databinding.ActivityFormPeminjamanBinding
import com.example.projekpim.ui.adapter.RingkasanAlatAdapter
import com.example.projekpim.ui.keranjang.KeranjangViewModel
import com.example.projekpim.ui.keranjang.KeranjangViewModelFactory
import com.example.projekpim.ui.riwayat.RiwayatActivity
import com.example.projekpim.utils.CartStorage
import com.example.projekpim.utils.PreferencesManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Catatan: Jika Anda tidak memiliki PlpViewModel, Anda akan mendapatkan error di baris di bawah.
// Saya berasumsi Anda sudah membuatnya.
class FormPeminjamanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormPeminjamanBinding
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var ringkasanAdapter: RingkasanAlatAdapter

    private val keranjangViewModel: KeranjangViewModel by lazy {
        ViewModelProvider(
            (application as PimApplication),
            KeranjangViewModelFactory()
        )[KeranjangViewModel::class.java]
    }

    private val plpViewModel: PlpViewModel by lazy {
        ViewModelProvider(this)[PlpViewModel::class.java]
    }

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    // Variabel state form
    private var selectedNip: String? = null
    private var selectedTanggal: String? = null
    private var selectedProdi: String? = null
    private var selectedMataKuliah: String? = null
    // VARIABEL BARU UNTUK NAMA DOSEN YANG DIPILIH
    private var selectedNamaDosen: String? = null
    private var selectedTools: List<Tool> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormPeminjamanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferencesManager = PreferencesManager(this)

        val jsonTools = intent.getStringExtra("selected_tools") ?: "[]"
        selectedTools = Gson().fromJson(jsonTools, object : TypeToken<List<Tool>>() {}.type)

        CartStorage.items.clear()
        CartStorage.items.addAll(selectedTools)

        setupToolbar()
        setupAutoFill()
        setupSpinnerProdi()
        // Panggil setup Dosen
        setupSpinnerDosenInitial()
        setupSpinnerPLPInitial()
        setupTimePickers()
        setupDatePicker()
        setupRecyclerView()
        setupRingkasanList()
        setupObservers()
        setupButtons()

        plpViewModel.loadPlp()

        autoFillTanggalPeminjaman()
        autoFillWaktuMulai()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Form Peminjaman"
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupAutoFill() {
        binding.etNamaPeminjam.setText(preferencesManager.getNama())
        binding.etNim.setText(preferencesManager.getNim())
        // Mengatur status enabled yang mungkin terlewat
        binding.etNamaPeminjam.isEnabled = false
        binding.etNim.isEnabled = false
    }

    // --- FUNGSIONALITAS PRODI, DOSEN & MATA KULIAH ---

    private fun getProdiAutoCompleteTextView(): AutoCompleteTextView? {
        return binding.tilProgramStudi.editText as? AutoCompleteTextView
    }

    private fun getMataKuliahAutoCompleteTextView(): AutoCompleteTextView? {
        return binding.tilMataKuliah.editText as? AutoCompleteTextView
    }

    // FUNGSI BARU UNTUK MENDAPATKAN AUTOCOMPLETETEXTVIEW DOSEN
    private fun getDosenAutoCompleteTextView(): AutoCompleteTextView? {
        // Asumsi: ID TextInputLayout Dosen adalah til_nama_dosen, dan ID AutoCompleteTextView-nya adalah etNamaDosen
        return binding.etNamaDosen as? AutoCompleteTextView
    }

    private fun setupSpinnerProdi() {
        val prodiList = coursesByProdi.keys.toList()
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, prodiList)

        getProdiAutoCompleteTextView()?.apply {
            setAdapter(adapter)
            setOnItemClickListener { _, _, position, _ ->
                selectedProdi = prodiList[position]
                // MUAT MATA KULIAH DAN DOSEN KETIKA PRODI DIPILIH
                loadMataKuliah(selectedProdi)
                loadDosen(selectedProdi)
                getMataKuliahAutoCompleteTextView()?.error = null
                getDosenAutoCompleteTextView()?.error = null
            }

            if (prodiList.isNotEmpty()) {
                setText(prodiList[0], false)
                selectedProdi = prodiList[0]
                // Panggil loading setelah set default
                loadMataKuliah(selectedProdi)
                loadDosen(selectedProdi)
            } else {
                setText("Tidak ada Program Studi", false)
                selectedProdi = null
                loadMataKuliah(null)
                loadDosen(null)
            }
        }
    }

    private fun loadMataKuliah(prodi: String?) {
        val mataKuliahTextView = getMataKuliahAutoCompleteTextView()
        selectedMataKuliah = null

        if (prodi.isNullOrEmpty() || !coursesByProdi.containsKey(prodi)) {
            mataKuliahTextView?.setText("Pilih Program Studi terlebih dahulu", false)
            val emptyAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, listOf<String>())
            mataKuliahTextView?.setAdapter(emptyAdapter)
            mataKuliahTextView?.isEnabled = false
            return
        }

        val courseList = coursesByProdi[prodi] ?: listOf()
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, courseList)

        mataKuliahTextView?.apply {
            setAdapter(adapter)
            isEnabled = true

            setOnItemClickListener { _, _, position, _ ->
                selectedMataKuliah = courseList[position]
            }

            if (courseList.isNotEmpty()) {
                setText("", false)
            } else {
                setText("Tidak ada Mata Kuliah tersedia", false)
            }
        }
    }

    // FUNGSI BARU UNTUK MEMUAT DAFTAR DOSEN BERDASARKAN PRODI
    private fun setupSpinnerDosenInitial() {
        val dosenTextView = getDosenAutoCompleteTextView()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            listOf("Pilih Program Studi terlebih dahulu")
        )
        dosenTextView?.setAdapter(adapter)
        dosenTextView?.isEnabled = false
        dosenTextView?.setText("Pilih Program Studi terlebih dahulu", false)
        selectedNamaDosen = null
    }

    private fun loadDosen(prodi: String?) {
        val dosenTextView = getDosenAutoCompleteTextView()
        selectedNamaDosen = null

        if (prodi.isNullOrEmpty() || !dosenByProdi.containsKey(prodi)) {
            setupSpinnerDosenInitial()
            return
        }

        val dosenList = dosenByProdi[prodi] ?: listOf()
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, dosenList)

        dosenTextView?.apply {
            setAdapter(adapter)
            isEnabled = true

            setOnItemClickListener { _, _, position, _ ->
                selectedNamaDosen = dosenList[position]
                dosenTextView.error = null // Clear error when item selected
            }

            if (dosenList.isNotEmpty()) {
                setText("", false) // Kosongkan, biarkan user memilih
            } else {
                setText("Tidak ada Dosen tersedia", false)
                isEnabled = false
            }
        }
    }

    // --- FUNGSIONALITAS PLP ---

    private fun getPlpAutoCompleteTextView(): AutoCompleteTextView? {
        return binding.tilPlp.editText as? AutoCompleteTextView
    }

    private fun setupSpinnerPLPInitial() {
        // Menggunakan AutoCompleteTextView yang baru
        val plpTextView = getPlpAutoCompleteTextView()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Memuat data PLP...")
        )
        plpTextView?.setAdapter(adapter)
        plpTextView?.isEnabled = false
        plpTextView?.setText("Memuat data PLP...", false)
    }

    private fun setupSpinnerPLPError() {
        val plpTextView = getPlpAutoCompleteTextView()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Data PLP tidak tersedia")
        )
        plpTextView?.setAdapter(adapter)
        plpTextView?.isEnabled = false
        plpTextView?.setText("Data PLP tidak tersedia", false)
    }

    private fun setupSpinnerPLP(plpList: List<com.example.projekpim.data.model.Plp>) {
        val plpTextView = getPlpAutoCompleteTextView()
        val displayList = plpList.map {
            "${it.nip} - ${it.nama}"
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, displayList)
        plpTextView?.setAdapter(adapter)
        plpTextView?.isEnabled = true

        plpTextView?.setOnItemClickListener { _, _, position, _ ->
            selectedNip = plpList[position].nip
        }

        if (plpList.isNotEmpty()) {
            // Pilih item pertama sebagai default
            plpTextView?.setText(displayList[0], false)
            selectedNip = plpList[0].nip
        } else {
            plpTextView?.setText("Pilih PLP...", false)
            selectedNip = null
        }
    }

    // --- FUNGSIONALITAS WAKTU & TANGGAL ---

    private fun autoFillTanggalPeminjaman() {
        val cal = Calendar.getInstance()
        selectedTanggal = dateFormat.format(cal.time)
        binding.etTanggalPeminjaman.setText(selectedTanggal)
        binding.etTanggalPeminjaman.isEnabled = false
    }

    private fun autoFillWaktuMulai() {
        val cal = Calendar.getInstance()
        val time = dateTimeFormat.format(cal.time)
        binding.etJamMulai.setText(time)
    }

    private fun setupTimePickers() {
        binding.etJamMulai.setOnClickListener { showTimePicker(true) }
        binding.etJamSelesai.setOnClickListener { showTimePicker(false) }
    }

    private fun showTimePicker(isStart: Boolean) {
        val cal = Calendar.getInstance()
        val waktuText = if (isStart) binding.etJamMulai.text.toString() else binding.etJamSelesai.text.toString()

        if (waktuText.isNotEmpty()) {
            try {
                // Perlu menghapus bagian tanggal agar hanya jam yang diparse (untuk populating picker)
                val parsedTime = dateTimeFormat.parse(waktuText)
                if (parsedTime != null) cal.time = parsedTime
            } catch (e: Exception) { /* Biarkan default */ }
        }

        // Ambil jam dan menit dari waktu yang sudah ada atau waktu sekarang
        val initialHour = cal.get(Calendar.HOUR_OF_DAY)
        val initialMinute = cal.get(Calendar.MINUTE)

        if (isStart) {
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    // Ambil tanggal hari ini (atau dari etTanggalPeminjaman jika diimplementasikan DatePicker)
                    val dateCal = Calendar.getInstance()
                    try {
                        val date = dateFormat.parse(selectedTanggal ?: dateFormat.format(dateCal.time))
                        if (date != null) dateCal.time = date
                    } catch (e: Exception) { /* ignore */ }

                    dateCal.set(Calendar.HOUR_OF_DAY, hour)
                    dateCal.set(Calendar.MINUTE, minute)
                    dateCal.set(Calendar.SECOND, 0)

                    val time = dateTimeFormat.format(dateCal.time)
                    binding.etJamMulai.setText(time)

                    if (hour < 7 || hour >= 18) {
                        Snackbar.make(binding.root,"Peringatan: Waktu di luar jam operasional (07:00 - 18:00)", Snackbar.LENGTH_LONG)
                            .setBackgroundTint(ContextCompat.getColor(this, R.color.orange)).setTextColor(Color.WHITE).show()
                    }
                    if (!binding.etJamSelesai.text.isNullOrEmpty()) validateWaktuKembali()
                },
                initialHour,
                initialMinute,
                true
            ).show()
        } else {
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    if (hour > 18 || (hour == 18 && minute > 0)) {
                        Snackbar.make(binding.root, "Waktu kembali maksimal jam 18:00", Snackbar.LENGTH_LONG)
                            .setBackgroundTint(ContextCompat.getColor(this, R.color.red)).setTextColor(Color.WHITE).show()
                        return@TimePickerDialog
                    }

                    // Ambil tanggal hari ini (atau dari etTanggalPeminjaman jika diimplementasikan DatePicker)
                    val dateCal = Calendar.getInstance()
                    try {
                        val date = dateFormat.parse(selectedTanggal ?: dateFormat.format(dateCal.time))
                        if (date != null) dateCal.time = date
                    } catch (e: Exception) { /* ignore */ }

                    dateCal.set(Calendar.HOUR_OF_DAY, hour)
                    dateCal.set(Calendar.MINUTE, minute)
                    dateCal.set(Calendar.SECOND, 0)
                    val waktuKembaliTime = dateCal.time

                    val waktuMulaiText = binding.etJamMulai.text.toString()
                    if (waktuMulaiText.isNotEmpty()) {
                        try {
                            val waktuMulai = dateTimeFormat.parse(waktuMulaiText)
                            if (waktuMulai != null && (waktuKembaliTime.before(waktuMulai) || waktuKembaliTime == waktuMulai)) {
                                Snackbar.make(binding.root, "Waktu kembali harus setelah waktu mulai", Snackbar.LENGTH_LONG)
                                    .setBackgroundTint(ContextCompat.getColor(this, R.color.red)).setTextColor(Color.WHITE).show()
                                return@TimePickerDialog
                            }
                        } catch (e: Exception) { android.util.Log.e("FormPeminjaman", "Error validating waktu: ${e.message}") }
                    }

                    if (hour < 7) {
                        Snackbar.make(binding.root, "Peringatan: Waktu di luar jam operasional (07:00 - 18:00)", Snackbar.LENGTH_LONG)
                            .setBackgroundTint(ContextCompat.getColor(this, R.color.orange)).setTextColor(Color.WHITE).show()
                    }

                    binding.etJamSelesai.setText(dateTimeFormat.format(waktuKembaliTime))
                },
                initialHour.coerceAtMost(18),
                initialMinute,
                true
            ).show()
        }
    }

    private fun validateWaktuKembali() {
        val waktuMulaiText = binding.etJamMulai.text.toString()
        val waktuKembaliText = binding.etJamSelesai.text.toString()

        if (waktuMulaiText.isNotEmpty() && waktuKembaliText.isNotEmpty()) {
            try {
                val waktuMulai = dateTimeFormat.parse(waktuMulaiText)
                val waktuKembali = dateTimeFormat.parse(waktuKembaliText)

                if (waktuMulai != null && waktuKembali != null) {
                    val calKembali = Calendar.getInstance().apply { time = waktuKembali }

                    if (calKembali.get(Calendar.HOUR_OF_DAY) > 18 || (calKembali.get(Calendar.HOUR_OF_DAY) == 18 && calKembali.get(Calendar.MINUTE) > 0)) {
                        binding.etJamSelesai.error = "Waktu kembali maksimal jam 18:00"
                        binding.etJamSelesai.setText("")
                    } else if (waktuKembali.before(waktuMulai) || waktuKembali == waktuMulai) {
                        binding.etJamSelesai.error = "Waktu kembali harus setelah waktu mulai"
                        binding.etJamSelesai.setText("")
                    } else {
                        binding.etJamSelesai.error = null
                    }
                }
            } catch (e: Exception) { android.util.Log.e("FormPeminjaman", "Error validating waktu: ${e.message}") }
        }
    }

    private fun setupDatePicker() {
        binding.etTanggalPeminjaman.setOnClickListener {
            Snackbar.make(
                binding.root,
                "Tanggal peminjaman otomatis diisi dengan tanggal hari ini",
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    private fun setupRecyclerView() {
        ringkasanAdapter = RingkasanAlatAdapter(CartStorage.items)
        binding.rvRingkasanAlat.layoutManager = LinearLayoutManager(this)
        binding.rvRingkasanAlat.adapter = ringkasanAdapter
    }

    private fun setupRingkasanList() {
        binding.rvRingkasanAlat.visibility = if (CartStorage.items.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun setupObservers() {
        keranjangViewModel.peminjamanResult.observe(this) { response ->
            response?.let {
                // Sembunyikan progress bar setelah hasil diterima
                binding.progressBar.visibility = View.GONE

                if (it.status == true) {
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Pengajuan Berhasil")
                        .setMessage(
                            "Pengajuan peminjaman berhasil dikirim.\n\n" +
                                    "Status saat ini: Menunggu Konfirmasi\n\n" +
                                    "Silakan tunggu konfirmasi dari PLP melalui website. " +
                                    "Status akan berubah menjadi 'Dipinjam' setelah dikonfirmasi. " +
                                    "Jika melewati waktu pengembalian, status akan menjadi 'Terlambat'."
                        )
                        .setPositiveButton("OK") { _, _ ->
                            // Kosongkan keranjang setelah berhasil diajukan
                            CartStorage.items.clear()
                            startActivity(
                                Intent(this, RiwayatActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                                }
                            )
                            finish()
                        }
                        .setCancelable(false)
                        .show()
                } else {
                    Snackbar.make(binding.root, it.message ?: "Gagal", Snackbar.LENGTH_LONG)
                        .setBackgroundTint(ContextCompat.getColor(this, R.color.red))
                        .setTextColor(Color.WHITE)
                        .show()
                }

                // BARIS YANG DIPERBAIKI: Panggil fungsi reset di ViewModel.
                // Asumsi: KeranjangViewModel memiliki fungsi resetPeminjamanResult().
                keranjangViewModel.resetPeminjamanResult()
            }
        }

        plpViewModel.plpList.observe(this) {
            if (it.isNotEmpty()) {
                setupSpinnerPLP(it)
            } else {
                setupSpinnerPLPError()
            }
        }

        plpViewModel.error.observe(this) { errorMsg ->
            errorMsg?.let {
                android.util.Log.e("FormPeminjaman", "PLP Error: $it")
                setupSpinnerPLPError()
            }
        }
    }

    private fun setupButtons() {
        binding.btnAjukan.setOnClickListener {
            if (validateForm()) {
                binding.progressBar.visibility = View.VISIBLE // Tampilkan progress bar saat submit
                submitPeminjaman()
            }
        }
        binding.btnBatal.setOnClickListener { finish() }
    }

    private fun validateForm(): Boolean {
        // ... (Logika validasi Anda yang sudah ada)
        getDosenAutoCompleteTextView()?.error = null // Ganti dari binding.etNamaDosen.error
        getProdiAutoCompleteTextView()?.error = null
        getMataKuliahAutoCompleteTextView()?.error = null
        getPlpAutoCompleteTextView()?.error = null
        binding.etJamMulai.error = null
        binding.etJamSelesai.error = null

        // VALIDASI NAMA DOSEN (Sekarang harus dipilih, tidak boleh kosong)
        if (selectedNamaDosen.isNullOrEmpty()) {
            getDosenAutoCompleteTextView()?.error = "Nama dosen harus dipilih"
            return false
        }

        if (selectedProdi.isNullOrEmpty()) {
            getProdiAutoCompleteTextView()?.error = "Program Studi harus dipilih"
            return false
        }

        if (selectedMataKuliah.isNullOrEmpty()) {
            getMataKuliahAutoCompleteTextView()?.error = "Mata kuliah harus dipilih"
            return false
        }

        if (selectedNip.isNullOrEmpty()) {
            getPlpAutoCompleteTextView()?.error = "PLP Penanggung Jawab harus dipilih"
            Snackbar.make(binding.root, "PLP Penanggung Jawab harus dipilih", Snackbar.LENGTH_SHORT)
                .show()
            return false
        }

        val waktuMulaiText = binding.etJamMulai.text.toString()
        val waktuKembaliText = binding.etJamSelesai.text.toString()

        if (waktuMulaiText.isEmpty()) {
            binding.etJamMulai.error = "Waktu mulai harus diisi"
            return false
        }
        if (waktuKembaliText.isEmpty()) {
            binding.etJamSelesai.error = "Waktu kembali harus diisi"
            return false
        }

        try {
            val waktuKembali = dateTimeFormat.parse(waktuKembaliText)
            val waktuMulai = dateTimeFormat.parse(waktuMulaiText)

            if (waktuKembali == null || waktuMulai == null) {
                binding.etJamSelesai.error = "Format waktu tidak valid"
                return false
            }

            val calKembali = Calendar.getInstance().apply { time = waktuKembali }
            val hour = calKembali.get(Calendar.HOUR_OF_DAY)

            if (hour > 18 || (hour == 18 && calKembali.get(Calendar.MINUTE) > 0)) {
                binding.etJamSelesai.error = "Waktu kembali maksimal jam 18:00"
                return false
            }

            // Memastikan waktu mulai dan kembali tidak di luar jam operasional
            val calMulai = Calendar.getInstance().apply { time = waktuMulai }
            val hourMulai = calMulai.get(Calendar.HOUR_OF_DAY)
            if (hourMulai < 7 || hourMulai >= 18) {
                binding.etJamMulai.error = "Waktu di luar jam operasional (07:00 - 18:00)"
                return false
            }
            if (hour < 7 || hour >= 18) {
                binding.etJamSelesai.error = "Waktu di luar jam operasional (07:00 - 18:00)"
                return false
            }


            if (waktuKembali.before(waktuMulai) || waktuKembali == waktuMulai) {
                binding.etJamSelesai.error = "Waktu kembali harus setelah waktu mulai"
                return false
            }

        } catch (e: Exception) {
            binding.etJamSelesai.error = "Format waktu tidak valid"
            return false
        }

        if (selectedTanggal.isNullOrEmpty()) {
            binding.etTanggalPeminjaman.error = "Tanggal harus diisi"
            return false
        }
        if (CartStorage.items.isEmpty()) {
            Snackbar.make(binding.root, "Pilih minimal 1 alat", Snackbar.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun submitPeminjaman() {
        val request = PeminjamanRequest(
            nim = preferencesManager.getNim()!!,
            // GUNAKAN VARIABEL YANG DIPILIH DARI DROPDOWN
            nama_dosen_pengampu = selectedNamaDosen!!,
            mata_kuliah = selectedMataKuliah!!,
            nip = selectedNip!!,
            tanggal = selectedTanggal!!,
            waktu_pinjam = binding.etJamMulai.text.toString(),
            waktu_kembali = binding.etJamSelesai.text.toString(),
            tools = CartStorage.items.map {
                PeminjamanTool(it.nomor_alat, it.qty)
            }
        )

        keranjangViewModel.submitPeminjamanForm(request)
    }

    companion object {
        private val coursesByProdi = mapOf(
            "TIO" to listOf(
                "Proses Industri Manufaktur 1",
                "Proses Industri Manufaktur 2",
                "Metrology"
            ),
            "TRO" to listOf(
                "Pemesinan 1",
                "Pemesinan 2",
                "Pengukuran Teknik",
                "Produksi Dies 1",
                "Produksi Dies 2",
                "Produksi Jigs & Fixtures 1",
                "Produksi Jigs & Fixtures 2",
                "Produksi Mold 1",
                "Produksi Mold 2"
            )
        )

        // DATA DUMMY BARU UNTUK DOSEN BERDASARKAN PRODI
        private val dosenByProdi = mapOf(
            "TIO" to listOf(
                "Muhamad Agus",
                "Amrin"
            ),
            "TRO" to listOf(
                "Abdul Wahid",
                "Edwin Syahrial S.",
                "Sanurya Putri",
                "Ridho Hans G.",
                "Adinda Rahmah Shalihah",
                "Desy Agustin",
                "Hikari Q. Nurhadi",
                "Fadhil F. Nurhadi",
                "Safril",
                "Adam Satria"
            )
        )
    }
}
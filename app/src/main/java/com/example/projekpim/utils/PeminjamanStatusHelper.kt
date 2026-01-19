package com.example.projekpim.utils

import com.example.projekpim.data.model.RiwayatPeminjaman
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.graphics.Color // Tambahkan impor ini

object PeminjamanStatusHelper {

    // Menggunakan Locale.US untuk format tanggal standar, lebih aman di Android
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    // Valid status values dari database
    private val validStatuses = setOf(
        "menunggu konfirmasi",
        "dipinjam",
        "terlambat",
        "dikembalikan",
        "selesai",
        "ditolak" // Tambahkan status 'ditolak'
    )

    /**
     * Menghitung status peminjaman.
     * Logika Prioritas:
     * 1. Status NULL atau Kosong → Menunggu Konfirmasi (Ini adalah Perbaikan Utama)
     * 2. Gunakan Status Final dari DB (Dikembalikan, Ditolak)
     * 3. Cek Keterlambatan (Jika sudah Dipinjam/Status Aktif)
     * 4. Status Default (Dipinjam)
     */
    fun calculateStatus(riwayat: RiwayatPeminjaman): String {
        // Log raw data untuk debugging
        android.util.Log.d("PeminjamanStatusHelper",
            "Raw data - no_pinjam: ${riwayat.no_pinjam}, " +
                    "status: ${riwayat.status}, " +
                    "waktu_pinjam: ${riwayat.waktu_pinjam}, " +
                    "tanggal: ${riwayat.tanggal}")

        val statusFromDb = riwayat.status?.trim()?.lowercase()
        val waktuPinjam = riwayat.waktu_pinjam?.trim()?.lowercase()

        // --- Prioritas 1: Handle Status NULL/Kosong (Pengajuan Baru) ---
        if (statusFromDb.isNullOrBlank() || statusFromDb == "null") {
            android.util.Log.d("PeminjamanStatusHelper",
                "P1: DB Status is NULL/Empty -> Returning 'Menunggu Konfirmasi' (no_pinjam: ${riwayat.no_pinjam})")
            return "Menunggu Konfirmasi"
        }

        // --- Prioritas 2: Gunakan Status Final/Konkret dari DB ---
        if (validStatuses.contains(statusFromDb)) {
            // Capitalize first letter dan konversi 'dikembalikan' menjadi 'selesai'
            val displayStatus = capitalizeStatus(statusFromDb)

            // Jika status final (Ditolak, Selesai), langsung kembalikan
            if (displayStatus == "Ditolak" || displayStatus == "Selesai") {
                android.util.Log.d("PeminjamanStatusHelper", "P2: DB Status is Final -> Returning '$displayStatus'")
                return displayStatus
            }
            // Jika status adalah "Dipinjam" atau "Terlambat", kita lanjutkan ke cek waktu
        } else {
            android.util.Log.w("PeminjamanStatusHelper",
                "Invalid status from DB: $statusFromDb, falling back to calculation.")
        }

        // --- Prioritas 3: Cek Keterlambatan (Hanya untuk status aktif) ---

        // Jika status yang ada di DB adalah 'dipinjam' atau 'terlambat'
        // ATAU jika status DB NULL, tapi waktu_pinjam sudah terisi (status aktif secara implisit)
        if (statusFromDb == "dipinjam" || statusFromDb == "terlambat" || (!waktuPinjam.isNullOrBlank() && waktuPinjam != "null")) {
            val waktuKembali = riwayat.waktu_kembali?.trim()
            if (!waktuKembali.isNullOrBlank() && waktuKembali != "null") {
                try {
                    val waktuKembaliDate = parseWaktuKembali(waktuKembali, riwayat.tanggal)
                    if (waktuKembaliDate != null) {
                        val sekarang = Calendar.getInstance().time

                        if (sekarang.after(waktuKembaliDate)) {
                            android.util.Log.d("PeminjamanStatusHelper",
                                "P3: Past return time -> Terlambat")
                            return "Terlambat"
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PeminjamanStatusHelper",
                        "Error parsing waktu_kembali: ${e.message}, waktu_kembali: $waktuKembali")
                }
            }
        }

        // --- Prioritas 4: Status Default untuk Aktif ---
        android.util.Log.d("PeminjamanStatusHelper",
            "P4: Confirmed and not past return time -> Dipinjam")
        return "Dipinjam"
    }

    // Fungsi untuk mengkapitalisasi status dan membuat alias 'selesai'
    private fun capitalizeStatus(status: String): String {
        val capitalized = status.split(" ").joinToString(" ") { word ->
            if (word.isNotEmpty()) {
                word[0].uppercaseChar() + word.substring(1).lowercase()
            } else {
                word
            }
        }
        // Konversi 'Dikembalikan' menjadi 'Selesai' untuk tampilan
        return if (capitalized == "Dikembalikan") "Selesai" else capitalized
    }


    /**
     * Parse waktu_kembali dengan handle format datetime lengkap atau time saja
     */
    private fun parseWaktuKembali(waktuKembali: String, tanggal: String?): java.util.Date? {
        // ... (Fungsi ini relatif aman) ...
        return try {
            // Coba parse sebagai datetime lengkap (yyyy-MM-dd HH:mm:ss)
            if (waktuKembali.contains(" ") && waktuKembali.length >= 19) {
                dateTimeFormat.parse(waktuKembali)
            }
            // Jika format time saja (HH:mm:ss), gabungkan dengan tanggal
            else if (waktuKembali.matches(Regex("\\d{2}:\\d{2}:\\d{2}"))) {
                val tanggalStr = tanggal?.trim() ?: ""
                if (tanggalStr.isNotBlank() && tanggalStr != "null") {
                    val actualDate = if (tanggalStr.contains(" ")) tanggalStr.split(" ")[0] else tanggalStr
                    dateTimeFormat.parse("$actualDate $waktuKembali")
                } else {
                    // Fallback: Jika tidak ada tanggal, gunakan tanggal hari ini
                    val today = dateFormat.format(Calendar.getInstance().time)
                    dateTimeFormat.parse("$today $waktuKembali")
                }
            } else {
                // Coba parse langsung
                dateTimeFormat.parse(waktuKembali)
            }
        } catch (e: Exception) {
            android.util.Log.e("PeminjamanStatusHelper",
                "Error parsing waktu_kembali: ${e.message}, waktu_kembali: $waktuKembali, tanggal: $tanggal")
            null
        }
    }

    /**
     * Mendapatkan warna text untuk status
     */
    fun getStatusTextColor(status: String): Int {
        return when (status.lowercase()) {
            "dipinjam" -> Color.parseColor("#4CAF50")
            "terlambat" -> Color.parseColor("#F44336")
            "menunggu konfirmasi" -> Color.parseColor("#FF9800")
            "dikembalikan", "selesai" -> Color.parseColor("#2196F3")
            "ditolak" -> Color.parseColor("#757575")
            else -> Color.parseColor("#757575")
        }
    }

    /**
     * Mendapatkan warna background untuk status badge
     */
    fun getStatusBackgroundColor(status: String): Int {
        return when (status.lowercase()) {
            "dipinjam" -> Color.parseColor("#E8F5E9")
            "terlambat" -> Color.parseColor("#FFEBEE")
            "menunggu konfirmasi" -> Color.parseColor("#FFF3E0")
            "dikembalikan", "selesai" -> Color.parseColor("#E3F2FD")
            "ditolak" -> Color.parseColor("#F5F5F5")
            else -> Color.parseColor("#F5F5F5")
        }
    }
}
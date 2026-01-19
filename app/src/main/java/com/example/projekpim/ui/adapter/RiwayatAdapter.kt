package com.example.projekpim.ui.adapter

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projekpim.R
import com.example.projekpim.data.model.RiwayatPeminjaman
import com.example.projekpim.ui.riwayat.DetailRiwayatActivity
import com.example.projekpim.utils.PeminjamanStatusHelper
import com.google.android.material.card.MaterialCardView

class RiwayatAdapter : RecyclerView.Adapter<RiwayatAdapter.RiwayatViewHolder>() {

    private val riwayatList = mutableListOf<RiwayatPeminjaman>()

    inner class RiwayatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNoPinjam: TextView = itemView.findViewById(R.id.tvNoPinjamRiwayat)
        val tvTanggal: TextView = itemView.findViewById(R.id.tvTanggalRiwayat)
        val tvWaktu: TextView = itemView.findViewById(R.id.tvWaktuRiwayat)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatusRiwayat)
        val cardStatus: MaterialCardView = itemView.findViewById(R.id.cardStatus)
        val ivDetail: ImageView = itemView.findViewById(R.id.ivDetailRiwayat)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_riwayat, parent, false)
        return RiwayatViewHolder(view)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        if (position >= riwayatList.size) {
            Log.e("RiwayatAdapter", "Position $position out of bounds, list size: ${riwayatList.size}")
            return
        }

        val riwayat = riwayatList[position]

        // --- Data Binding ---

        // Safe handling untuk no_pinjam
        val noPinjam = when {
            riwayat.no_pinjam.isNullOrBlank() -> "-"
            riwayat.no_pinjam == "null" -> "-"
            else -> riwayat.no_pinjam
        }
        holder.tvNoPinjam.text = noPinjam

        // Safe handling untuk tanggal
        val tanggal = when {
            riwayat.tanggal.isNullOrBlank() -> "-"
            riwayat.tanggal == "null" -> "-"
            else -> riwayat.tanggal
        }
        holder.tvTanggal.text = tanggal

        // Safe handling untuk waktu_pinjam dan waktu_kembali
        val waktuPinjam = when {
            riwayat.waktu_pinjam.isNullOrBlank() -> "-"
            riwayat.waktu_pinjam == "null" -> "-"
            else -> {
                try {
                    val parts = riwayat.waktu_pinjam.split(" ")
                    if (parts.size > 1) parts[1] else riwayat.waktu_pinjam
                } catch (e: Exception) {
                    riwayat.waktu_pinjam
                }
            }
        }
        val waktuKembali = when {
            // Ketika status NULL/Menunggu Konfirmasi, waktu_kembali seringkali belum kembali
            riwayat.waktu_kembali.isNullOrBlank() -> "Belum Kembali"
            riwayat.waktu_kembali == "null" -> "Belum Kembali"
            else -> {
                try {
                    val parts = riwayat.waktu_kembali.split(" ")
                    if (parts.size > 1) parts[1] else riwayat.waktu_kembali
                } catch (e: Exception) {
                    riwayat.waktu_kembali
                }
            }
        }
        holder.tvWaktu.text = "$waktuPinjam - $waktuKembali"

        // Log raw data sebelum calculateStatus untuk debugging
        Log.d("RiwayatAdapter",
            "Raw data - no_pinjam: ${riwayat.no_pinjam}, " +
                    "status: ${riwayat.status}, " +
                    "waktu_pinjam: ${riwayat.waktu_pinjam}, " +
                    "waktu_kembali: ${riwayat.waktu_kembali}, " +
                    "tanggal: ${riwayat.tanggal}")

        // --- Logika Status (Mengandalkan PeminjamanStatusHelper) ---

        // PeminjamanStatusHelper sudah menangani:
        // 1. Status DB: NULL -> "Menunggu Konfirmasi"
        // 2. Status DB: Dipinjam/Terlambat/Selesai
        val calculatedStatus = PeminjamanStatusHelper.calculateStatus(riwayat)

        Log.d("RiwayatAdapter", "Calculated status: $calculatedStatus (no_pinjam: ${riwayat.no_pinjam})")

        holder.tvStatus.text = calculatedStatus

        // Set warna dan background status badge menggunakan helper
        holder.tvStatus.setTextColor(PeminjamanStatusHelper.getStatusTextColor(calculatedStatus))
        holder.cardStatus.setCardBackgroundColor(PeminjamanStatusHelper.getStatusBackgroundColor(calculatedStatus))

        // Click listener untuk icon mata (detail)
        holder.ivDetail.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetailRiwayatActivity::class.java).apply {
                // Pass data melalui Intent
                putExtra("no_pinjam", riwayat.no_pinjam)
                putExtra("tanggal", riwayat.tanggal)
                putExtra("waktu_pinjam", riwayat.waktu_pinjam)
                putExtra("waktu_kembali", riwayat.waktu_kembali)
                putExtra("status", calculatedStatus)
            }
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = riwayatList.size

    fun updateList(newList: List<RiwayatPeminjaman>) {
        Log.d("RiwayatAdapter", "updateList called with ${newList.size} items")
        riwayatList.clear()
        riwayatList.addAll(newList)
        notifyDataSetChanged()
        Log.d("RiwayatAdapter", "Adapter updated, itemCount: ${itemCount}")
    }
}
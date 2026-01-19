package com.example.projekpim.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projekpim.R
import com.example.projekpim.data.api.RetrofitClient
import com.example.projekpim.data.model.KeranjangItem

class KeranjangAdapter(
    private val keranjangItems: List<KeranjangItem>,
    private val onRemove: (Int) -> Unit,
    private val onQtyUpdate: (Int, Int) -> Unit // Callback untuk update qty: (alatId, newQty)
) : RecyclerView.Adapter<KeranjangAdapter.KeranjangViewHolder>() {

    inner class KeranjangViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgAlat: ImageView = itemView.findViewById(R.id.imgAlatKeranjang)
        val tvNamaAlat: TextView = itemView.findViewById(R.id.tvNamaAlatKeranjang)
        val tvQty: TextView = itemView.findViewById(R.id.tvQtyKeranjang)
        val btnHapus: ImageButton = itemView.findViewById(R.id.btnHapusKeranjang)
        val btnMinus: ImageButton = itemView.findViewById(R.id.btnMinusKeranjang)
        val btnPlus: ImageButton = itemView.findViewById(R.id.btnPlusKeranjang)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KeranjangViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_keranjang, parent, false)
        return KeranjangViewHolder(view)
    }

    override fun onBindViewHolder(holder: KeranjangViewHolder, position: Int) {
        val item = keranjangItems[position]

        holder.tvNamaAlat.text = item.alat.nama
        holder.tvQty.text = "Qty: ${item.qty}"

        val imageUrl = constructImageUrl(item.alat.gambar)

        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .into(holder.imgAlat)

        // Handle tombol hapus
        holder.btnHapus.setOnClickListener {
            onRemove(item.alat.id)
        }

        // Handle tombol minus (kurangi qty)
        holder.btnMinus.setOnClickListener {
            if (item.qty > 1) {
                val newQty = item.qty - 1
                onQtyUpdate(item.alat.id, newQty)
            } else {
                // Jika qty = 1, tampilkan pesan
                Toast.makeText(
                    holder.itemView.context,
                    "Minimal 1 item. Gunakan tombol hapus untuk menghapus item.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Handle tombol plus (tambah qty)
        holder.btnPlus.setOnClickListener {
            if (item.qty < item.alat.stok) {
                val newQty = item.qty + 1
                onQtyUpdate(item.alat.id, newQty)
            } else {
                Toast.makeText(
                    holder.itemView.context,
                    "Stok tidak mencukupi. Stok tersedia: ${item.alat.stok}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun getItemCount() = keranjangItems.size

    private fun constructImageUrl(gambar: String?): String {
        if (gambar.isNullOrBlank()) {
            return "" // Return empty string if path is null or blank
        }

        val baseUrl = RetrofitClient.BASE_URL

        // If 'gambar' is already a full URL, just return it.
        if (gambar.startsWith("http://") || gambar.startsWith("https://")) {
            return gambar
        }

        // Remove potential leading slash from the image path
        val cleanGambar = gambar.removePrefix("/")

        // Combine base URL and the clean path
        return baseUrl + cleanGambar
    }
}

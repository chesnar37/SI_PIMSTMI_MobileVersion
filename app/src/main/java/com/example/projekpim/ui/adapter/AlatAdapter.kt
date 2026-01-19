package com.example.projekpim.ui.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.projekpim.R
import com.example.projekpim.data.model.Alat
import com.example.projekpim.data.model.AlatItem
import com.example.projekpim.data.model.KeranjangItem

class AlatAdapter(
    private val alatList: List<AlatItem>,
    private val onAddToCart: (KeranjangItem) -> Unit
) : RecyclerView.Adapter<AlatAdapter.AlatViewHolder>() {

    inner class AlatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgAlat: ImageView = itemView.findViewById(R.id.imgAlat)
        val tvNamaAlat: TextView = itemView.findViewById(R.id.tvNamaAlat)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val tvStok: TextView = itemView.findViewById(R.id.tvStok)
        val tvKategoriBadge: TextView = itemView.findViewById(R.id.tvKategoriBadge)
        val tvStokBadge: TextView = itemView.findViewById(R.id.tvStokBadge)
        val tvKode: TextView = itemView.findViewById(R.id.tvKode)
        val tvJumlah: TextView = itemView.findViewById(R.id.tvJumlah)
        val btnMinus: ImageButton = itemView.findViewById(R.id.btnMinus)
        val btnPlus: ImageButton = itemView.findViewById(R.id.btnPlus)
        val btnTambah: ImageButton = itemView.findViewById(R.id.btnAddCart)

        var currentQty: Int = 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alat, parent, false)
        return AlatViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlatViewHolder, position: Int) {
        val alatItem = alatList[position]

        holder.tvNamaAlat.text = alatItem.nama_alat
        
        // Set product code
        holder.tvKode.text = "Kode: ${alatItem.nomor_alat}"
        
        // Set category badge with color based on category
        holder.tvKategoriBadge.text = alatItem.kategori
        val categoryColor = when (alatItem.kategori.lowercase()) {
            "cutting tools" -> ContextCompat.getColor(holder.itemView.context, R.color.category_cutting_tools)
            "mesin" -> ContextCompat.getColor(holder.itemView.context, R.color.category_mesin)
            "measure" -> ContextCompat.getColor(holder.itemView.context, R.color.category_measure)
            else -> ContextCompat.getColor(holder.itemView.context, R.color.blue_500)
        }
        // Create oval drawable with category color
        val categoryBadgeDrawable = GradientDrawable()
        categoryBadgeDrawable.shape = GradientDrawable.OVAL
        categoryBadgeDrawable.setColor(categoryColor)
        holder.tvKategoriBadge.background = categoryBadgeDrawable
        
        // Set stock badge
        holder.tvStokBadge.text = "Stok: ${alatItem.stok}"
        
        // Keep old text views for backward compatibility (hidden)
        holder.tvKategori.text = alatItem.kategori
        holder.tvStok.text = "Stok: ${alatItem.stok}"

        // Reset qty untuk setiap item
        holder.currentQty = 1
        holder.tvJumlah.text = "1"

        // Log gambar_url untuk debugging
        android.util.Log.d("AlatAdapter", "Loading image: ${alatItem.gambarUrl}")

        // Load image dengan Glide - menggunakan gambar_url langsung dari Laravel (FULL URL)
        Glide.with(holder.itemView.context)
            .load(alatItem.gambarUrl)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .fallback(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(holder.imgAlat)

        // Handle tombol minus
        holder.btnMinus.setOnClickListener {
            if (holder.currentQty > 1) {
                holder.currentQty--
                holder.tvJumlah.text = holder.currentQty.toString()
            }
        }

        // Handle tombol plus
        holder.btnPlus.setOnClickListener {
            if (holder.currentQty < alatItem.stok) {
                holder.currentQty++
                holder.tvJumlah.text = holder.currentQty.toString()
            }
        }

        // Handle icon keranjang
        holder.btnTambah.setOnClickListener {
            if (holder.currentQty > 0 && holder.currentQty <= alatItem.stok) {
                // Convert AlatItem to Alat for KeranjangItem
                val alatId = extractIdFromNomorAlat(alatItem.nomor_alat)
                // Menggunakan gambar_url langsung dari Laravel (FULL URL)
                val alat = Alat(
                    id = alatId,
                    nomor_alat = alatItem.nomor_alat,
                    nama = alatItem.nama_alat,
                    gambar = alatItem.gambarUrl ?: "",
                    stok = alatItem.stok,
                    deskripsi = alatItem.kategori
                )
                val keranjangItem = KeranjangItem(alat, holder.currentQty)
                onAddToCart(keranjangItem)
            }
        }
    }

    override fun getItemCount() = alatList.size


    // Helper function to extract ID from nomor_alat
    private fun extractIdFromNomorAlat(nomorAlat: String): Int {
        return try {
            val numbers = nomorAlat.filter { it.isDigit() }
            if (numbers.isNotEmpty()) {
                numbers.toInt()
            } else {
                nomorAlat.hashCode().and(0x7FFFFFFF)
            }
        } catch (e: Exception) {
            nomorAlat.hashCode().and(0x7FFFFFFF)
        }
    }
}

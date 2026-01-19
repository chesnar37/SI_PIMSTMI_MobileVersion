package com.example.projekpim.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projekpim.data.model.Tool
import com.example.projekpim.databinding.ItemRingkasanAlatBinding

class RingkasanAlatAdapter(private val list: List<Tool>) :
    RecyclerView.Adapter<RingkasanAlatAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemRingkasanAlatBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRingkasanAlatBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvNamaAlat.text = item.nama_alat
        holder.binding.tvKategori.text = item.kategori
        holder.binding.tvQty.text = "Qty: ${item.qty} x pcs"
    }

    override fun getItemCount(): Int = list.size
}

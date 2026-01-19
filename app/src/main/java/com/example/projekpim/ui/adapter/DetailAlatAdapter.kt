package com.example.projekpim.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projekpim.data.model.DetailAlat
import com.example.projekpim.databinding.ItemAlatDetailBinding

class DetailAlatAdapter(private val list: List<DetailAlat>) :
    RecyclerView.Adapter<DetailAlatAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemAlatDetailBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAlatDetailBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvNomorAlat.text = item.nomor_alat ?: "-"
        holder.binding.tvNamaAlat.text = item.nama_alat ?: "-"
        holder.binding.tvQty.text = "Qty: ${item.qty ?: 0}"
    }

    override fun getItemCount(): Int = list.size
}




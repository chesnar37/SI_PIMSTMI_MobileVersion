package com.example.projekpim.data.model
import com.google.gson.annotations.SerializedName

data class AlatItem(
    val nomor_alat: String,
    val nama_alat: String,
    val kategori: String,
    val stok: Int,

    @SerializedName("gambar_url")
    val gambarUrl: String?
)


data class AlatResponse(
    val status: Boolean,
    val message: String? = null,
    val data: List<AlatItem>
)

data class Alat(
    val id: Int,
    val nomor_alat: String?,
    val nama: String,
    val gambar: String,
    val stok: Int,
    val deskripsi: String? = null
)

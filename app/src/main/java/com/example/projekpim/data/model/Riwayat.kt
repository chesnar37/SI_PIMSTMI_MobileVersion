package com.example.projekpim.data.model

import com.google.gson.annotations.SerializedName

data class RiwayatPeminjaman(
    @SerializedName("no_pinjam")
    val no_pinjam: String?,
    
    @SerializedName("tanggal")
    val tanggal: String?,
    
    @SerializedName("waktu_pinjam")
    val waktu_pinjam: String?,
    
    @SerializedName("waktu_kembali")
    val waktu_kembali: String?,
    
    @SerializedName("status")
    val status: String?
)

data class RiwayatResponse(
    @SerializedName("status")
    val status: Boolean,
    
    @SerializedName("data")
    val data: List<RiwayatPeminjaman>?,
    
    @SerializedName("message")
    val message: String? = null
)

package com.example.projekpim.data.model

import com.google.gson.annotations.SerializedName

data class DetailAlat(
    @SerializedName("nomor_alat")
    val nomor_alat: String?,
    
    @SerializedName("nama_alat")
    val nama_alat: String?,
    
    @SerializedName("qty")
    val qty: Int?
)

data class DetailTransaksi(
    @SerializedName("no_pinjam")
    val no_pinjam: String?,
    
    @SerializedName("tanggal")
    val tanggal: String?,
    
    @SerializedName("waktu_pinjam")
    val waktu_pinjam: String?,
    
    @SerializedName("waktu_kembali")
    val waktu_kembali: String?,
    
    @SerializedName("status")
    val status: String?,
    
    @SerializedName("nim")
    val nim: String?,
    
    @SerializedName("nama_peminjam")
    val nama_peminjam: String?,
    
    @SerializedName("mata_kuliah")
    val mata_kuliah: String?,
    
    @SerializedName("dosen_pengampu")
    val dosen_pengampu: String?,
    
    @SerializedName("nip")
    val nip: String?,
    
    @SerializedName("admin_nama")
    val admin_nama: String?,
    
    @SerializedName("tools")
    val tools: List<DetailAlat>?
)

data class DetailTransaksiResponse(
    @SerializedName("status")
    val status: Boolean,
    
    @SerializedName("data")
    val data: DetailTransaksi?,
    
    @SerializedName("message")
    val message: String?
)




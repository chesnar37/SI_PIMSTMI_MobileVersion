package com.example.projekpim.data.model

data class KeranjangItem(
    val alat: Alat,
    var qty: Int
)

data class PeminjamanRequest(
    val nim: String,
    val nama_dosen_pengampu: String,
    val mata_kuliah: String,
    val nip: String,
    val tanggal: String,
    val waktu_pinjam: String,
    val waktu_kembali: String,
    val tools: List<PeminjamanTool>
)

data class PeminjamanTool(
    val nomor_alat: String,
    val qty: Int
)

data class PeminjamanResponse(
    val status: Boolean,
    val message: String,
    val data: PeminjamanData?
)

data class PeminjamanData(
    val id: Int?,
    val no_pinjam: String?,
    val nim: String?,
    val status: String?
)

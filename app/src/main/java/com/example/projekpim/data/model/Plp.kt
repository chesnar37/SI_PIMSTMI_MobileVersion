package com.example.projekpim.data.model

data class Plp(
    val nip: String,
    val nama: String?
)

data class PlpResponse(
    val status: Boolean,
    val message: String? = null,
    val data: List<Plp>?
)


package com.example.projekpim.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val nim: String,
    @SerializedName("nama") // atau "name" jika API menggunakan "name"
    val nama: String? = null,
    @SerializedName("tgl_lahir")
    val tglLahir: String
)

data class LoginRequest(
    val nim: String,
    @SerializedName("tgl_lahir")
    val tglLahir: String
)

data class LoginResponse(
    val status: Boolean,
    val message: String,
    val data: User?
)
package com.example.projekpim.data.api

import com.example.projekpim.data.model.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @FormUrlEncoded
    @POST("login")
    suspend fun login(
        @Field("nim") nim: String,
        @Field("tgl_lahir") tglLahir: String
    ): Response<LoginResponse>

    @GET("tools")
    suspend fun getAlat(
        @Query("kategori") kategori: String? = null,
        @Query("search") search: String? = null
    ): Response<AlatResponse>

    @POST("peminjaman")
    suspend fun createPeminjaman(@Body request: PeminjamanRequest): Response<PeminjamanResponse>

    @GET("peminjaman/{nim}")
    suspend fun getRiwayat(@Path("nim") nim: String): Response<RiwayatResponse>

    @GET("plp")
    suspend fun getPlp(): Response<ResponseBody>

    @GET("user/{nim}")
    suspend fun getUserProfile(@Path("nim") nim: String): Response<LoginResponse>

    @GET("peminjaman/detail/{no_pinjam}")
    suspend fun getDetailTransaksi(@Path("no_pinjam") noPinjam: String): Response<DetailTransaksiResponse>
}

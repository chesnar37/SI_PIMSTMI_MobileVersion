package com.example.projekpim.data.repository

import com.example.projekpim.data.api.ApiService
import com.example.projekpim.data.model.*
import okhttp3.ResponseBody
import retrofit2.Response

class PimRepository(private val apiService: ApiService) {

    suspend fun login(nim: String, tglLahir: String): Response<LoginResponse> {
        android.util.Log.d("PimRepository", "Login API call - NIM: $nim")
        val response = apiService.login(nim, tglLahir)
        android.util.Log.d("PimRepository", "Login response - Success: ${response.isSuccessful}, Status: ${response.code()}")
        if (response.isSuccessful && response.body() != null) {
            val loginResponse = response.body()
            android.util.Log.d("PimRepository", "Login response body - Status: ${loginResponse?.status}, Message: ${loginResponse?.message}")
            if (loginResponse?.data != null) {
                val user = loginResponse.data
                android.util.Log.d("PimRepository", "User data - NIM: ${user.nim}, Nama: ${user.nama}, TglLahir: ${user.tglLahir}")
            } else {
                android.util.Log.d("PimRepository", "Login response data is null")
            }
        } else {
            android.util.Log.e("PimRepository", "Login failed - Error body: ${response.errorBody()?.string()}")
        }
        return response
    }

    suspend fun getAlat(kategori: String? = null, search: String? = null): Response<AlatResponse> {
        android.util.Log.d("PimRepository", "GetAlat API call - kategori: $kategori, search: $search")
        val response = apiService.getAlat(kategori, search)
        android.util.Log.d("PimRepository", "GetAlat response - Success: ${response.isSuccessful}, Status: ${response.code()}")
        if (response.isSuccessful && response.body() != null) {
            val dataSize = response.body()?.data?.size ?: 0
            android.util.Log.d("PimRepository", "GetAlat data count: $dataSize")
            response.body()?.data?.forEachIndexed { index, alat ->
                android.util.Log.d("PimRepository", "Alat[$index] gambar_url: ${alat.gambarUrl}")
            }
        }
        return response
    }

    suspend fun createPeminjamanForm(request: PeminjamanRequest): Response<PeminjamanResponse> {
        return apiService.createPeminjaman(request)
    }

    suspend fun getRiwayat(nim: String): Response<RiwayatResponse> {
        return apiService.getRiwayat(nim)
    }

    suspend fun getPlp(): Response<ResponseBody> {
        android.util.Log.d("PimRepository", "GetPlp API call")
        val response = apiService.getPlp()
        android.util.Log.d("PimRepository", "GetPlp response - Success: ${response.isSuccessful}, Status: ${response.code()}")
        
        // Check Content-Type header
        val contentType = response.headers()["Content-Type"] ?: ""
        android.util.Log.d("PimRepository", "GetPlp Content-Type: $contentType")
        
        if (!response.isSuccessful) {
            val errorBody = try {
                response.errorBody()?.string()
            } catch (e: Exception) {
                "Error reading error body: ${e.message}"
            }
            android.util.Log.e("PimRepository", "GetPlp failed - Error body: $errorBody")
        }
        
        return response
    }

    suspend fun getDetailTransaksi(noPinjam: String): Response<DetailTransaksiResponse> {
        android.util.Log.d("PimRepository", "GetDetailTransaksi API call - noPinjam: $noPinjam")
        return apiService.getDetailTransaksi(noPinjam)
    }

    suspend fun getUserProfile(nim: String): Response<LoginResponse> {
        android.util.Log.d("PimRepository", "GetUserProfile API call - NIM: $nim")
        val response = apiService.getUserProfile(nim)
        android.util.Log.d("PimRepository", "GetUserProfile response - Success: ${response.isSuccessful}, Status: ${response.code()}")
        if (response.isSuccessful && response.body() != null) {
            val userResponse = response.body()
            android.util.Log.d("PimRepository", "GetUserProfile response body - Status: ${userResponse?.status}, Message: ${userResponse?.message}")
            if (userResponse?.data != null) {
                val user = userResponse.data
                android.util.Log.d("PimRepository", "User profile - NIM: ${user.nim}, Nama: ${user.nama}, TglLahir: ${user.tglLahir}")
            } else {
                android.util.Log.d("PimRepository", "GetUserProfile response data is null")
            }
        } else {
            android.util.Log.e("PimRepository", "GetUserProfile failed - Error body: ${response.errorBody()?.string()}")
        }
        return response
    }
}

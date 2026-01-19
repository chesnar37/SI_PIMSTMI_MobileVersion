package com.example.projekpim.ui.keranjang

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekpim.data.api.RetrofitClient
import com.example.projekpim.data.model.KeranjangItem
import com.example.projekpim.data.model.PeminjamanRequest
import com.example.projekpim.data.model.PeminjamanResponse
import com.example.projekpim.data.repository.PimRepository
import com.google.gson.Gson
import kotlinx.coroutines.launch

class KeranjangViewModel : ViewModel() {
    private val repository = PimRepository(RetrofitClient.apiService)

    private val _keranjangItems = MutableLiveData<List<KeranjangItem>>()
    val keranjangItems: LiveData<List<KeranjangItem>> = _keranjangItems

    private val _peminjamanResult = MutableLiveData<PeminjamanResponse?>()
    val peminjamanResult: LiveData<PeminjamanResponse?> = _peminjamanResult // Dipakai oleh Activity

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        _keranjangItems.value = emptyList()
    }

    // --- FUNGSI RESET BARU ---
    /**
     * Mengatur ulang hasil peminjaman menjadi null.
     * Dipanggil dari Activity/Fragment setelah Observer selesai memproses respons.
     */
    fun resetPeminjamanResult() {
        _peminjamanResult.value = null
    }
    // -------------------------

    fun addToKeranjang(item: KeranjangItem) {
        val currentList = _keranjangItems.value?.toMutableList() ?: mutableListOf()
        val existingIndex = currentList.indexOfFirst { it.alat.id == item.alat.id }

        if (existingIndex >= 0) {
            currentList[existingIndex].qty += item.qty
        } else {
            currentList.add(item)
        }

        _keranjangItems.value = currentList
    }

    fun removeFromKeranjang(alatId: Int) {
        val currentList = _keranjangItems.value?.toMutableList() ?: mutableListOf()
        currentList.removeAll { it.alat.id == alatId }
        _keranjangItems.value = currentList
    }

    fun updateQty(alatId: Int, qty: Int) {
        val currentList = _keranjangItems.value?.toMutableList() ?: mutableListOf()
        val index = currentList.indexOfFirst { it.alat.id == alatId }
        if (index >= 0) {
            val item = currentList[index]
            // Validasi: qty harus antara 1 dan stok yang tersedia
            val newQty = qty.coerceIn(1, item.alat.stok)
            if (newQty != item.qty) {
                currentList[index].qty = newQty
                _keranjangItems.value = currentList
            }
        }
    }

    fun getTotalItems(): Int {
        return _keranjangItems.value?.sumOf { it.qty } ?: 0
    }

    fun clearKeranjang() {
        _keranjangItems.value = emptyList()
    }

    fun submitPeminjamanForm(request: PeminjamanRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            // TIDAK perlu mereset _peminjamanResult di sini,
            // karena observer di Activity akan meresetnya setelah berhasil diproses

            try {
                android.util.Log.d("KeranjangViewModel", "Submitting peminjaman request: $request")
                val response = repository.createPeminjamanForm(request)

                android.util.Log.d("KeranjangViewModel", "Response code: ${response.code()}")
                android.util.Log.d("KeranjangViewModel", "Response isSuccessful: ${response.isSuccessful}")

                // Read errorBody once and store it
                val errorBodyString = try {
                    response.errorBody()?.string()
                } catch (e: Exception) {
                    android.util.Log.e("KeranjangViewModel", "Error reading errorBody: ${e.message}")
                    null
                }
                android.util.Log.d("KeranjangViewModel", "Response errorBody: $errorBodyString")

                val responseBody = response.body()
                android.util.Log.d("KeranjangViewModel", "Response body: ${Gson().toJson(responseBody)}")

                // Handle response
                if (response.isSuccessful) {
                    if (responseBody?.status == true) {
                        android.util.Log.d("KeranjangViewModel", "Peminjaman berhasil, setting result")
                        _peminjamanResult.value = responseBody
                        // Clear keranjang setelah berhasil
                        _keranjangItems.value = emptyList()
                    } else if (responseBody != null) {
                        // Response successful, tapi status false dari backend
                        val errorMsg = responseBody.message ?: "Gagal mengirim peminjaman (Backend Status: False)"
                        android.util.Log.e("KeranjangViewModel", "Response status false: $errorMsg")
                        _error.value = errorMsg
                        _peminjamanResult.value = responseBody // Biarkan Activity melihat responsnya
                    } else {
                        // Response body null tapi isSuccessful true (misalnya 204 No Content)
                        android.util.Log.w("KeranjangViewModel", "Response body is null but isSuccessful is true, assuming success")
                        _peminjamanResult.value = PeminjamanResponse(
                            status = true,
                            message = "Pengajuan berhasil dikirim (No Content)",
                            data = null
                        )
                        _keranjangItems.value = emptyList()
                    }
                } else {
                    // Response tidak successful (Code 4xx, 5xx)
                    android.util.Log.e("KeranjangViewModel", "Response not successful. Code: ${response.code()}, Error body: $errorBodyString")

                    val errorMsg = if (errorBodyString != null) {
                        try {
                            // Coba parse error body sebagai JSON
                            val errorResponse = Gson().fromJson(errorBodyString, PeminjamanResponse::class.java)
                            errorResponse.message ?: "Gagal mengirim peminjaman (Error Code: ${response.code()})"
                        } catch (e: Exception) {
                            "Error: ${errorBodyString} (Code: ${response.code()})"
                        }
                    } else {
                        response.message() ?: "Gagal mengirim peminjaman (Code: ${response.code()})"
                    }
                    _error.value = errorMsg

                    // Set result dengan status false agar observer peminjamanResult terpanggil
                    _peminjamanResult.value = PeminjamanResponse(
                        status = false,
                        message = errorMsg,
                        data = null
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("KeranjangViewModel", "Exception during submit: ${e.message}", e)
                e.printStackTrace()
                val errorMsg = "Koneksi Gagal: ${e.message ?: "Unknown error"}"
                _error.value = errorMsg
                // Set result dengan status false agar observer peminjamanResult terpanggil
                _peminjamanResult.value = PeminjamanResponse(
                    status = false,
                    message = errorMsg,
                    data = null
                )
            } finally {
                _isLoading.value = false
                android.util.Log.d("KeranjangViewModel", "Loading finished")
            }
        }
    }
}
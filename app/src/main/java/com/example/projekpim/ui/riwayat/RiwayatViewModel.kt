package com.example.projekpim.ui.riwayat

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekpim.data.api.RetrofitClient
import com.example.projekpim.data.model.RiwayatPeminjaman
import com.example.projekpim.data.repository.PimRepository
import kotlinx.coroutines.launch

class RiwayatViewModel : ViewModel() {
    private val repository = PimRepository(RetrofitClient.apiService)

    private val _riwayatList = MutableLiveData<List<RiwayatPeminjaman>>()
    val riwayatList: LiveData<List<RiwayatPeminjaman>> = _riwayatList

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Simpan NIM yang sedang digunakan untuk validasi
    private var currentNim: String? = null

    companion object {
        private const val TAG = "RiwayatViewModel"
    }

    fun loadRiwayat(nim: String) {
        Log.d(TAG, "loadRiwayat: Starting to load riwayat for NIM: $nim")
        
        // Validasi NIM tidak kosong
        if (nim.isBlank()) {
            Log.e(TAG, "loadRiwayat: NIM is blank!")
            _error.value = "NIM tidak valid"
            _isLoading.value = false
            return
        }
        
        // Simpan NIM yang sedang digunakan
        currentNim = nim.trim()
        
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                Log.d(TAG, "loadRiwayat: Calling repository.getRiwayat($currentNim)")
                val response = repository.getRiwayat(currentNim!!)
                
                Log.d(TAG, "loadRiwayat: Response received - isSuccessful: ${response.isSuccessful}, body: ${response.body()}")
                
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()
                    Log.d(TAG, "loadRiwayat: Response body status: ${body?.status}, data size: ${body?.data?.size ?: 0}")
                    
                    if (body?.status == true) {
                        val rawDataList = body.data ?: emptyList()
                        Log.d(TAG, "loadRiwayat: Success! Received ${rawDataList.size} items from API for NIM: $currentNim")
                        
                        // Backend seharusnya sudah memfilter berdasarkan NIM yang dikirim
                        // API endpoint: GET riwayat.php?nim={nim}
                        // Jadi semua data yang diterima seharusnya sudah sesuai dengan NIM user yang login
                        val filteredList = rawDataList
                        
                        Log.d(TAG, "loadRiwayat: Displaying ${filteredList.size} items for user with NIM: $currentNim")
                        Log.d(TAG, "loadRiwayat: Note - Backend should have filtered by NIM. If wrong data appears, check backend API.")
                        
                        // Log setiap item untuk debugging
                        filteredList.forEachIndexed { index, item ->
                            Log.d(TAG, "loadRiwayat: Item[$index] for NIM $currentNim - no_pinjam: ${item.no_pinjam}, tanggal: ${item.tanggal}, waktu_pinjam: ${item.waktu_pinjam}, waktu_kembali: ${item.waktu_kembali}, status: ${item.status}")
                        }
                        
                        _riwayatList.value = filteredList
                        Log.d(TAG, "loadRiwayat: LiveData updated with ${filteredList.size} items for NIM: $currentNim")
                    } else {
                        val errorMsg = "Gagal memuat riwayat: ${body?.message ?: "Status false"}"
                        Log.e(TAG, "loadRiwayat: $errorMsg")
                        _error.value = errorMsg
                        // Jangan timpa data yang sudah ada jika error
                        if (_riwayatList.value == null || _riwayatList.value!!.isEmpty()) {
                            _riwayatList.value = emptyList()
                        }
                    }
                } else {
                    val errorMsg = "Gagal memuat riwayat: Response tidak berhasil atau body null"
                    Log.e(TAG, "loadRiwayat: $errorMsg - Code: ${response.code()}, Message: ${response.message()}")
                    _error.value = errorMsg
                    // Jangan timpa data yang sudah ada jika error
                    if (_riwayatList.value == null || _riwayatList.value!!.isEmpty()) {
                        _riwayatList.value = emptyList()
                    }
                }
            } catch (e: Exception) {
                val errorMsg = "Error: ${e.message}"
                Log.e(TAG, "loadRiwayat: Exception occurred", e)
                _error.value = errorMsg
                // Jangan timpa data yang sudah ada jika error
                if (_riwayatList.value == null || _riwayatList.value!!.isEmpty()) {
                    _riwayatList.value = emptyList()
                }
            } finally {
                _isLoading.value = false
                Log.d(TAG, "loadRiwayat: Loading completed")
            }
        }
    }
}

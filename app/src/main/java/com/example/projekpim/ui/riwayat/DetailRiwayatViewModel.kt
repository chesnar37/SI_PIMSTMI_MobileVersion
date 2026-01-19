package com.example.projekpim.ui.riwayat

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekpim.data.api.RetrofitClient
import com.example.projekpim.data.model.DetailTransaksi
import com.example.projekpim.data.repository.PimRepository
import kotlinx.coroutines.launch

class DetailRiwayatViewModel : ViewModel() {
    private val repository = PimRepository(RetrofitClient.apiService)

    private val _detailTransaksi = MutableLiveData<DetailTransaksi?>()
    val detailTransaksi: LiveData<DetailTransaksi?> = _detailTransaksi

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    companion object {
        private const val TAG = "DetailRiwayatViewModel"
    }

    fun loadDetailTransaksi(noPinjam: String) {
        Log.d(TAG, "loadDetailTransaksi: Starting to load detail for noPinjam: $noPinjam")
        
        // Validasi noPinjam tidak kosong
        if (noPinjam.isBlank() || noPinjam == "-") {
            Log.e(TAG, "loadDetailTransaksi: noPinjam is blank or invalid!")
            _error.value = "Nomor pinjam tidak valid"
            _isLoading.value = false
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                Log.d(TAG, "loadDetailTransaksi: Calling repository.getDetailTransaksi($noPinjam)")
                val response = repository.getDetailTransaksi(noPinjam.trim())
                
                Log.d(TAG, "loadDetailTransaksi: Response received - isSuccessful: ${response.isSuccessful}, body: ${response.body()}")
                
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()
                    Log.d(TAG, "loadDetailTransaksi: Response body status: ${body?.status}, data: ${body?.data}")
                    
                    if (body?.status == true) {
                        val detailData = body.data
                        Log.d(TAG, "loadDetailTransaksi: Success! Received detail data for noPinjam: $noPinjam")
                        Log.d(TAG, "loadDetailTransaksi: Detail - no_pinjam: ${detailData?.no_pinjam}, tanggal: ${detailData?.tanggal}, status: ${detailData?.status}")
                        Log.d(TAG, "loadDetailTransaksi: Tools count: ${detailData?.tools?.size ?: 0}")
                        
                        _detailTransaksi.value = detailData
                        Log.d(TAG, "loadDetailTransaksi: LiveData updated with detail data")
                    } else {
                        val errorMsg = "Gagal memuat detail transaksi: ${body?.message ?: "Status false"}"
                        Log.e(TAG, "loadDetailTransaksi: $errorMsg")
                        _error.value = errorMsg
                    }
                } else {
                    val errorMsg = "Gagal memuat detail transaksi: Response tidak berhasil atau body null"
                    Log.e(TAG, "loadDetailTransaksi: $errorMsg - Code: ${response.code()}, Message: ${response.message()}")
                    _error.value = errorMsg
                }
            } catch (e: Exception) {
                val errorMsg = "Error: ${e.message}"
                Log.e(TAG, "loadDetailTransaksi: Exception occurred", e)
                _error.value = errorMsg
            } finally {
                _isLoading.value = false
                Log.d(TAG, "loadDetailTransaksi: Loading completed")
            }
        }
    }
}




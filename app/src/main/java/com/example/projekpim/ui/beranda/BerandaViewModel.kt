package com.example.projekpim.ui.beranda

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekpim.data.api.RetrofitClient
import com.example.projekpim.data.model.AlatItem
import com.example.projekpim.data.repository.PimRepository
import kotlinx.coroutines.launch

class BerandaViewModel : ViewModel() {
    private val repository = PimRepository(RetrofitClient.apiService)

    private val _alatList = MutableLiveData<List<AlatItem>>()
    
    private val _filteredList = MutableLiveData<List<AlatItem>>()
    val filteredList: LiveData<List<AlatItem>> = _filteredList

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var currentSearchQuery: String = ""
    private var currentKategoriFilter: String? = null

    fun loadAlat() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val response = repository.getAlat()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()
                    if (body?.status == true) {
                        val data = body.data ?: emptyList()
                        _alatList.value = data
                        applyFilters()
                    } else {
                        _error.value = "Gagal memuat data alat"
                    }
                } else {
                    _error.value = "Gagal memuat data alat"
                }
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun filterByKategori(kategori: String?) {
        currentKategoriFilter = kategori
        applyFilters()
    }

    fun search(query: String) {
        currentSearchQuery = query
        applyFilters()
    }

    private fun applyFilters() {
        val allItems = _alatList.value ?: emptyList()
        var tempFilteredList = allItems

        currentKategoriFilter?.let { kategori ->
            if (kategori != "Semua") {
                tempFilteredList = tempFilteredList.filter {
                    it.kategori.equals(kategori, ignoreCase = true)
                }
            }
        }

        if (currentSearchQuery.isNotBlank()) {
            tempFilteredList = tempFilteredList.filter {
                it.nama_alat.contains(currentSearchQuery, ignoreCase = true) ||
                it.kategori.contains(currentSearchQuery, ignoreCase = true) ||
                it.nomor_alat.contains(currentSearchQuery, ignoreCase = true)
            }
        }
        _filteredList.value = tempFilteredList
    }
}

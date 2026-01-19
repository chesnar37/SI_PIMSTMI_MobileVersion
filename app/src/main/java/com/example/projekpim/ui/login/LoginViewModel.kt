package com.example.projekpim.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekpim.data.api.RetrofitClient
import com.example.projekpim.data.model.LoginResponse
import com.example.projekpim.data.repository.PimRepository
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val repository = PimRepository(RetrofitClient.apiService)
    
    private val _loginResult = MutableLiveData<LoginResponse?>()
    val loginResult: LiveData<LoginResponse?> = _loginResult
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    fun login(nim: String, tglLahir: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val response = repository.login(nim, tglLahir)
                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()
                    if (loginResponse?.status == true && loginResponse.data != null) {
                        _loginResult.value = loginResponse
                    } else {
                        _error.value = loginResponse?.message ?: "Login gagal"
                    }
                } else {
                    _error.value = response.body()?.message ?: "Login gagal"
                }
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}













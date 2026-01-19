package com.example.projekpim.ui.peminjaman

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekpim.data.api.RetrofitClient
import com.example.projekpim.data.model.Plp
import com.example.projekpim.data.model.PlpResponse
import com.example.projekpim.data.repository.PimRepository
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import okhttp3.ResponseBody
import kotlinx.coroutines.launch

class PlpViewModel : ViewModel() {
    private val repository = PimRepository(RetrofitClient.apiService)

    private val _plpList = MutableLiveData<List<Plp>>(emptyList())
    val plpList: LiveData<List<Plp>> = _plpList

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadPlp() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                Log.d("PlpViewModel", "Loading PLP data from API...")
                val response = repository.getPlp()
                Log.d("PlpViewModel", "Response code: ${response.code()}")
                Log.d("PlpViewModel", "Response isSuccessful: ${response.isSuccessful}")
                
                // Check Content-Type header
                val contentType = response.headers()["Content-Type"] ?: ""
                Log.d("PlpViewModel", "Content-Type: $contentType")
                
                if (contentType.contains("text/html", ignoreCase = true)) {
                    // Server mengembalikan HTML bukan JSON
                    val errorMsg = "⚠️ Backend mengembalikan HTML bukan JSON.\n\n" +
                            "Pastikan route /api/plp di Laravel mengembalikan JSON response:\n" +
                            "Route::get('/plp', function() {\n" +
                            "    return response()->json([...]);\n" +
                            "});\n\n" +
                            "Bukan view HTML."
                    Log.e("PlpViewModel", errorMsg)
                    _error.value = errorMsg
                    _plpList.value = emptyList()
                    return@launch
                }
                
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    if (responseBody != null) {
                        try {
                            // Parse ResponseBody manual dengan Gson
                            val jsonString = responseBody.string()
                            Log.d("PlpViewModel", "Response body string length: ${jsonString.length}")
                            
                            // Cek apakah string dimulai dengan HTML tag
                            if (jsonString.trimStart().startsWith("<!DOCTYPE", ignoreCase = true) ||
                                jsonString.trimStart().startsWith("<html", ignoreCase = true)) {
                                val errorMsg = "⚠️ Backend mengembalikan HTML bukan JSON.\n\n" +
                                        "Perbaiki route /api/plp di Laravel untuk mengembalikan JSON:\n" +
                                        "Route::get('/plp', [PlpController::class, 'index']);\n" +
                                        "// Di controller: return response()->json(\$data);"
                                Log.e("PlpViewModel", errorMsg)
                                _error.value = errorMsg
                                _plpList.value = emptyList()
                                return@launch
                            }
                            
                            // Parse JSON manual
                            val gson = Gson()
                            val plpResponse = gson.fromJson(jsonString, PlpResponse::class.java)
                            
                            Log.d("PlpViewModel", "Response body status: ${plpResponse.status}")
                            Log.d("PlpViewModel", "Response body data size: ${plpResponse.data?.size ?: 0}")
                            
                            if (plpResponse.status == true) {
                                val plpData = plpResponse.data ?: emptyList()
                                Log.d("PlpViewModel", "PLP data loaded: ${plpData.size} items")
                                plpData.forEach { plp ->
                                    Log.d("PlpViewModel", "PLP: ${plp.nip} - ${plp.nama}")
                                }
                                _plpList.value = plpData
                            } else {
                                val errorMsg = "Gagal memuat data PLP: ${plpResponse.message ?: "status false"}"
                                Log.e("PlpViewModel", errorMsg)
                                _error.value = errorMsg
                                _plpList.value = emptyList()
                            }
                        } catch (e: JsonSyntaxException) {
                            // Gson parsing error - kemungkinan server mengembalikan HTML atau format tidak valid
                            val errorMsg = "Format respons tidak valid. Endpoint API /plp mungkin tidak tersedia."
                            Log.e("PlpViewModel", errorMsg, e)
                            _error.value = errorMsg
                            _plpList.value = emptyList()
                        } catch (e: Exception) {
                            val errorMsg = "Error parsing response: ${e.message}"
                            Log.e("PlpViewModel", errorMsg, e)
                            _error.value = errorMsg
                            _plpList.value = emptyList()
                        }
                    } else {
                        val errorMsg = "Response body is null"
                        Log.e("PlpViewModel", errorMsg)
                        _error.value = errorMsg
                        _plpList.value = emptyList()
                    }
                } else {
                    val errorBody = try {
                        response.errorBody()?.string()
                    } catch (e: Exception) {
                        "Error reading error body: ${e.message}"
                    }
                    val errorMsg = "Gagal memuat data PLP: ${response.code()} - ${response.message()}"
                    Log.e("PlpViewModel", errorMsg)
                    Log.e("PlpViewModel", "Error body: $errorBody")
                    _error.value = errorMsg
                    // Tetap set empty list agar UI tidak crash
                    _plpList.value = emptyList()
                }
            } catch (e: Exception) {
                val errorMsg = "Terjadi kesalahan saat memuat data PLP: ${e.message}"
                Log.e("PlpViewModel", errorMsg, e)
                _error.value = errorMsg
                _plpList.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}

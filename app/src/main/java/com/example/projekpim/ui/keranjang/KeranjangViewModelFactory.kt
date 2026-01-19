package com.example.projekpim.ui.keranjang

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class KeranjangViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(KeranjangViewModel::class.java)) {
            return KeranjangViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}



















package com.example.projekpim.utils

import com.example.projekpim.ui.keranjang.KeranjangViewModel

object KeranjangManager {
    fun clear(viewModel: KeranjangViewModel) {
        // Clear keranjang items dari ViewModel
        viewModel.clearKeranjang()
        // Clear CartStorage
        CartStorage.clear()
    }
}


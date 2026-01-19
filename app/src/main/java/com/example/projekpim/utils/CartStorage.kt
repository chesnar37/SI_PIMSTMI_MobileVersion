package com.example.projekpim.utils

import com.example.projekpim.data.model.Tool

object CartStorage {
    val items = mutableListOf<Tool>()
    
    fun clear() {
        items.clear()
    }
    
    fun addItem(tool: Tool) {
        val existingIndex = items.indexOfFirst { it.nomor_alat == tool.nomor_alat }
        if (existingIndex >= 0) {
            items[existingIndex] = items[existingIndex].copy(qty = items[existingIndex].qty + tool.qty)
        } else {
            items.add(tool)
        }
    }
    
    fun removeItem(nomorAlat: String) {
        items.removeAll { it.nomor_alat == nomorAlat }
    }
}













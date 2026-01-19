package com.example.projekpim.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "PimPrefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_NIM = "nim"
        private const val KEY_NAMA = "nama"
        private const val KEY_TANGGAL_LAHIR = "tanggal_lahir"
        private const val KEY_EMAIL = "email"
        private const val KEY_KELAS = "kelas"
    }

    fun saveLogin(nim: String, nama: String, tanggalLahir: String, email: String, kelas: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_NIM, nim)
            putString(KEY_NAMA, nama)
            putString(KEY_TANGGAL_LAHIR, tanggalLahir)
            putString(KEY_EMAIL, email)
            putString(KEY_KELAS, kelas)
            apply()
        }
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getNim(): String? {
        return prefs.getString(KEY_NIM, null)
    }

    fun getNama(): String? {
        return prefs.getString(KEY_NAMA, null)
    }

    fun getTanggalLahir(): String? {
        return prefs.getString(KEY_TANGGAL_LAHIR, null)
    }

    fun getEmail(): String? {
        return prefs.getString(KEY_EMAIL, null)
    }

    fun getKelas(): String? {
        return prefs.getString(KEY_KELAS, null)
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}

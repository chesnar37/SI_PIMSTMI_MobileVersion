package com.example.projekpim.ui.main

import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.projekpim.PimApplication
import com.example.projekpim.R
import com.example.projekpim.databinding.ActivityMainBinding
import com.example.projekpim.ui.beranda.BerandaViewModel
import com.example.projekpim.ui.beranda.HomeFragment
import com.example.projekpim.ui.keranjang.KeranjangFragment
import com.example.projekpim.ui.keranjang.KeranjangViewModel
import com.example.projekpim.ui.keranjang.KeranjangViewModelFactory
import com.example.projekpim.ui.profile.ProfileFragment
import com.example.projekpim.utils.PreferencesManager

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val berandaViewModel: BerandaViewModel by viewModels()
    private val keranjangViewModel: KeranjangViewModel by lazy {
        ViewModelProvider(
            application as PimApplication,
            KeranjangViewModelFactory()
        )[KeranjangViewModel::class.java]
    }
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var tvPageTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferencesManager = PreferencesManager(this)

        // Cek login
        if (!preferencesManager.isLoggedIn()) {
            finish()
            return
        }

        setSupportActionBar(binding.toolbar)
        
        // Dapatkan reference ke TextView title halaman
        tvPageTitle = binding.toolbar.findViewById(R.id.tvPageTitle)

        setupBottomNavigation()

        // Load default fragment (Home)
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
            tvPageTitle.text = "Beranda"
        }

        // Update badge keranjang
        keranjangViewModel.keranjangItems.observe(this) {
            invalidateOptionsMenu()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    tvPageTitle.text = "Beranda"
                    true
                }
                R.id.nav_keranjang -> {
                    loadFragment(KeranjangFragment())
                    tvPageTitle.text = "Keranjang"
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    tvPageTitle.text = "Profile"
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val item = menu.findItem(R.id.menu_keranjang)
        if (item != null) {
            val totalItems = keranjangViewModel.getTotalItems()
            val icon = ContextCompat.getDrawable(this, R.drawable.ic_shopping_cart)
            icon?.setTint(Color.WHITE)
            item.icon = icon
            if (totalItems > 0) {
                item.title = "Keranjang ($totalItems)"
            } else {
                item.title = "Keranjang"
            }
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_keranjang -> {
                binding.bottomNavigation.selectedItemId = R.id.nav_keranjang
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}










package com.example.projekpim.ui.beranda

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.projekpim.R
import com.example.projekpim.databinding.FragmentHomeBinding
import com.example.projekpim.ui.adapter.AlatAdapter
import com.example.projekpim.ui.keranjang.KeranjangViewModel
import com.example.projekpim.ui.keranjang.KeranjangViewModelFactory
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BerandaViewModel by activityViewModels()
    private val keranjangViewModel: KeranjangViewModel by activityViewModels {
        KeranjangViewModelFactory()
    }
    private lateinit var alatAdapter: AlatAdapter

    private val kategoriList = listOf("Semua", "Cutting Tools", "Mesin", "Measure")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinner()
        setupSearch()
        setupRecyclerView()
        setupObservers()
        viewModel.loadAlat()
    }

    private fun setupSpinner() {
        binding.btnKategori.setOnClickListener { view ->
            val popupMenu = android.widget.PopupMenu(requireContext(), view)
            kategoriList.forEachIndexed { index, kategori ->
                popupMenu.menu.add(0, index, index, kategori)
            }
            
            popupMenu.setOnMenuItemClickListener { item: MenuItem ->
                val position = item.itemId
                val selectedKategori = if (position == 0) null else kategoriList[position]
                binding.btnKategori.text = kategoriList[position]
                viewModel.filterByKategori(selectedKategori)
                true
            }
            
            popupMenu.show()
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.search(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupRecyclerView() {
        alatAdapter = AlatAdapter(emptyList()) { keranjangItem ->
            keranjangViewModel.addToKeranjang(keranjangItem)
            showItemAddedSnackbar("${keranjangItem.alat.nama} ditambahkan ke keranjang")
        }

        binding.rvAlat.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvAlat.adapter = alatAdapter
    }

    private fun setupObservers() {
        viewModel.filteredList.observe(viewLifecycleOwner) { alatList ->
            if (alatList.isEmpty()) {
                binding.rvAlat.visibility = View.GONE
                binding.tvEmptyState.visibility = View.VISIBLE
            } else {
                binding.rvAlat.visibility = View.VISIBLE
                binding.tvEmptyState.visibility = View.GONE
                alatAdapter = AlatAdapter(alatList) { keranjangItem ->
                    keranjangViewModel.addToKeranjang(keranjangItem)
                    showItemAddedSnackbar("${keranjangItem.alat.nama} ditambahkan ke keranjang")
                }
                binding.rvAlat.adapter = alatAdapter
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                if (it.contains("Tidak ada data", ignoreCase = true)) {
                    binding.rvAlat.visibility = View.GONE
                    binding.tvEmptyState.visibility = View.VISIBLE
                } else {
                    Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            if (isLoading) {
                binding.rvAlat.visibility = View.GONE
                binding.tvEmptyState.visibility = View.GONE
            }
        }
    }

    private fun showItemAddedSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(ContextCompat.getColor(requireContext(), R.color.green))
            .setTextColor(Color.WHITE)
            .setActionTextColor(Color.WHITE)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}






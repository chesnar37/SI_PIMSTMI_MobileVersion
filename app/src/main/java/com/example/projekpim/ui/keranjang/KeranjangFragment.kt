package com.example.projekpim.ui.keranjang

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projekpim.databinding.FragmentKeranjangBinding
import com.example.projekpim.data.model.Tool
import com.example.projekpim.ui.adapter.KeranjangAdapter
import com.example.projekpim.ui.peminjaman.FormPeminjamanActivity
import com.example.projekpim.utils.PreferencesManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class KeranjangFragment : Fragment() {
    private var _binding: FragmentKeranjangBinding? = null
    private val binding get() = _binding!!

    private val viewModel: KeranjangViewModel by activityViewModels {
        KeranjangViewModelFactory()
    }
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var keranjangAdapter: KeranjangAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKeranjangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferencesManager = PreferencesManager(requireContext())

        setupRecyclerView()
        setupObservers()

        binding.btnSubmit.setOnClickListener {
            val items = viewModel.keranjangItems.value
            if (items.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Keranjang kosong", Toast.LENGTH_SHORT).show()
            } else {
                // Convert KeranjangItem to Tool format
                val tools = items.mapNotNull { keranjangItem ->
                    val nomorAlat = keranjangItem.alat.nomor_alat ?: return@mapNotNull null
                    val kategori = keranjangItem.alat.deskripsi ?: "Tidak ada kategori"
                    Tool(
                        nomor_alat = nomorAlat,
                        nama_alat = keranjangItem.alat.nama,
                        kategori = kategori,
                        qty = keranjangItem.qty,
                        stok = keranjangItem.alat.stok,
                        gambar_url = keranjangItem.alat.gambar
                    )
                }
                
                if (tools.isEmpty()) {
                    Toast.makeText(requireContext(), "Tidak ada alat yang valid", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                // Convert to JSON and send via intent
                val jsonTools = Gson().toJson(tools)
                val intent = android.content.Intent(requireContext(), FormPeminjamanActivity::class.java)
                intent.putExtra("selected_tools", jsonTools)
                startActivity(intent)
            }
        }
    }

    private fun setupRecyclerView() {
        keranjangAdapter = KeranjangAdapter(
            emptyList(),
            onRemove = { alatId ->
                viewModel.removeFromKeranjang(alatId)
            },
            onQtyUpdate = { alatId, newQty ->
                viewModel.updateQty(alatId, newQty)
            }
        )

        binding.rvKeranjang.layoutManager = LinearLayoutManager(requireContext())
        binding.rvKeranjang.adapter = keranjangAdapter
    }

    private fun setupObservers() {
        viewModel.keranjangItems.observe(viewLifecycleOwner) { items ->
            if (items.isEmpty()) {
                binding.rvKeranjang.visibility = View.GONE
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.btnSubmit.visibility = View.GONE
            } else {
                binding.rvKeranjang.visibility = View.VISIBLE
                binding.tvEmptyState.visibility = View.GONE
                binding.btnSubmit.visibility = View.VISIBLE
                keranjangAdapter = KeranjangAdapter(
                    items,
                    onRemove = { alatId ->
                        viewModel.removeFromKeranjang(alatId)
                    },
                    onQtyUpdate = { alatId, newQty ->
                        viewModel.updateQty(alatId, newQty)
                    }
                )
                binding.rvKeranjang.adapter = keranjangAdapter
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


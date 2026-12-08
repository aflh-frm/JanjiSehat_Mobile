package com.example.janjisehat.jelajah

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.janjisehat.BaseActivity
import com.example.janjisehat.DetailDokterActivity
import com.example.janjisehat.R
import com.example.janjisehat.data.DokterRepository
import com.example.janjisehat.databinding.FragmentJelajahBinding
import com.example.janjisehat.databinding.ItemCategoryChipBinding
import com.example.janjisehat.util.applySystemBarsPadding
import com.example.janjisehat.util.setLightStatusBar
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * 05 Cari Dokter.
 * Materi: Toolbar + MenuProvider (P9), TextInputLayout clear_text (P9), ChipGroup (P9),
 * RecyclerView + LinearLayoutManager (P10), AlertDialog (P4), Intent putExtra (P4).
 */
class JelajahFragment : Fragment() {

    private var _binding: FragmentJelajahBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: DokterListAdapter
    private var selectedCategory = DokterRepository.SPESIALIS_SEMUA
    private var priceFilter = DokterRepository.BiayaFilter.SEMUA

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJelajahBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.root.applySystemBarsPadding(bottom = false)

        // Ambil kategori / kata kunci yang dikirim dari Beranda
        val (category, query) = (requireActivity() as BaseActivity).consumePendingFilter()
        if (category != null) selectedCategory = category
        if (query != null) binding.etSearch.setText(query)

        // Option menu filter di Toolbar
        // Toolbar sebagai Action Bar (materi P7) + option menu dengan MenuProvider (materi P9)
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Cari Dokter"

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_jelajah, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_filter -> {
                        showPriceFilterDialog()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        // RecyclerView: wajib diberi layoutManager dan adapter (materi Pertemuan 10)
        adapter = DokterListAdapter { dokter ->
            val intent = Intent(requireContext(), DetailDokterActivity::class.java)
            intent.putExtra(DetailDokterActivity.EXTRA_DOKTER_ID, dokter.id)
            startActivity(intent)
        }
        binding.rvDokter.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDokter.adapter = adapter

        setupCategoryChips()
        binding.etSearch.doAfterTextChanged { applyFilter() }
        applyFilter()
        loadDokterFromSupabase()
    }

    override fun onResume() {
        super.onResume()
        requireActivity().setLightStatusBar(true)
    }

    private fun setupCategoryChips() {
        DokterRepository.categories.forEach { category ->
            val chip = ItemCategoryChipBinding.inflate(layoutInflater, binding.chipGroupCategory, false).root
            chip.id = View.generateViewId()
            chip.text = category
            binding.chipGroupCategory.addView(chip)
            if (category == selectedCategory) binding.chipGroupCategory.check(chip.id)
        }
        binding.chipGroupCategory.setOnCheckedStateChangeListener { group, checkedIds ->
            val chipId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            selectedCategory = group.findViewById<Chip>(chipId).text.toString()
            applyFilter()
        }
    }

    private fun showPriceFilterDialog() {
        val options = DokterRepository.BiayaFilter.entries
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Filter Biaya")
            .setSingleChoiceItems(
                options.map { it.label }.toTypedArray(),
                options.indexOf(priceFilter)
            ) { dialog, which ->
                priceFilter = options[which]
                applyFilter()
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun applyFilter() {
        val result = DokterRepository.search(
            query = binding.etSearch.text?.toString().orEmpty(),
            category = selectedCategory,
            priceFilter = priceFilter
        )
        adapter.submit(result)

        val filterInfo = if (priceFilter == DokterRepository.BiayaFilter.SEMUA) "" else " • ${priceFilter.label}"
        binding.tvResultInfo.text = "${result.size} jadwal dokter ditemukan$filterInfo"
        binding.layoutEmpty.visibility = if (result.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /** Sinkron data dokter dari Supabase, lalu tampilkan ulang hasil filter. */
    private fun loadDokterFromSupabase() {
        viewLifecycleOwner.lifecycleScope.launch {
            val success = DokterRepository.syncFromSupabase()
            if (_binding == null) return@launch
            if (success) {
                applyFilter()
            } else {
                Toast.makeText(requireContext(), "Offline: menampilkan data lokal", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

package com.example.janjisehat.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.janjisehat.BaseActivity
import com.example.janjisehat.DetailDokterActivity
import com.example.janjisehat.R
import com.example.janjisehat.data.DokterRepository
import com.example.janjisehat.data.SessionManager
import com.example.janjisehat.data.JanjiRepository
import com.example.janjisehat.databinding.FragmentHomeBinding
import com.example.janjisehat.databinding.ItemCategoryChipBinding
import com.example.janjisehat.util.applySystemBarsPadding
import com.example.janjisehat.util.initials
import com.example.janjisehat.util.setLightStatusBar
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * 04 Beranda Pasien.
 * Materi: Fragment + ViewBinding (P7), SharedPreferences (P6), GridLayout & Chip (P9),
 * Intent putExtra (P4), Glide (Custom Adapter), Snackbar (P4).
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private var selectedCategory = DokterRepository.SPESIALIS_SEMUA

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.applySystemBarsPadding(bottom = false)

        // Nama user diambil dari SharedPreferences (tidak bergantung pada Intent)
        val name = SessionManager(requireContext()).currentName
        binding.tvAvatar.text = name.initials()
        binding.tvGreeting.text = "Halo, $name"

        binding.btnNotification.setOnClickListener {
            Snackbar.make(binding.root, "Belum ada pengingat janji temu", Snackbar.LENGTH_SHORT).show()
        }

        // Pencarian: tekan tombol cari di keyboard atau tombol filter -> tab Jelajah
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                openJelajah(query = binding.etSearch.text.toString())
                true
            } else {
                false
            }
        }
        binding.btnFilter.setOnClickListener {
            openJelajah(query = binding.etSearch.text.toString())
        }

        binding.cardCariDokter.setOnClickListener { openJelajah() }
        binding.cardJanjiSaya.setOnClickListener {
            (requireActivity() as BaseActivity).openTab(R.id.nav_janji)
        }
        binding.tvSeeAll.setOnClickListener { openJelajah(category = selectedCategory) }

        setupCategoryChips()
        showDokterTerbaru()

        // Ambil jadwal dokter dari Supabase, lalu muat ulang daftar "Jadwal Dokter Terdekat"
        viewLifecycleOwner.lifecycleScope.launch {
            if (DokterRepository.syncFromSupabase() && _binding != null) showDokterTerbaru()
        }
    }

    override fun onResume() {
        super.onResume()
        requireActivity().setLightStatusBar(false)
        val total = JanjiRepository(requireContext()).getAll().size
        binding.tvJanjiCount.text = if (total == 0) "Status & kartu antrean" else "$total janji temu"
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
            showDokterTerbaru()
        }
    }

    /** "Jadwal Dokter Terdekat" dengan RecyclerView horizontal. */
    private fun showDokterTerbaru() {
        val dokterList = DokterRepository.getLatest(selectedCategory)
        binding.rvLatest.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvLatest.adapter = DokterCardAdapter(dokterList) { dokter -> openDetail(dokter.id) }
        binding.tvLatestEmpty.visibility = if (dokterList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openDetail(dokterId: Int) {
        val intent = Intent(requireContext(), DetailDokterActivity::class.java)
        intent.putExtra(DetailDokterActivity.EXTRA_DOKTER_ID, dokterId)
        startActivity(intent)
    }

    private fun openJelajah(category: String? = null, query: String? = null) {
        (requireActivity() as BaseActivity).openJelajah(category, query?.takeIf { it.isNotBlank() })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

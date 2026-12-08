package com.example.janjisehat.janji

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import com.example.janjisehat.BaseActivity
import com.example.janjisehat.R
import com.example.janjisehat.data.JanjiRepository
import com.example.janjisehat.databinding.FragmentJanjiBinding
import com.example.janjisehat.util.applySystemBarsPadding
import com.example.janjisehat.util.setLightStatusBar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator

/**
 * 07 Janji Saya.
 * Materi Pertemuan 10: TabLayout + ViewPager2 + TabLayoutMediator, ikon dan badge pada tab.
 * Isi tiap tab: JanjiListFragment (ListView + Custom Adapter).
 */
class JanjiFragment : Fragment() {

    private var _binding: FragmentJanjiBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: JanjiRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJanjiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.root.applySystemBarsPadding(bottom = false)
        repository = JanjiRepository(requireContext())

        // Toolbar sebagai Action Bar + option menu dengan MenuProvider
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Janji Saya"

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_janji, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_confirm_simulation -> {
                        confirmSimulation()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        // Banner muncul jika baru saja mengirim bukti pembayaran
        val fromPayment = (requireActivity() as BaseActivity).consumeJanjiSuccess()
        if (fromPayment) binding.bannerSuccess.visibility = View.VISIBLE
        binding.bannerSuccess.setOnClickListener { it.visibility = View.GONE }

        // 1. Inisialisasi adapter dan pasang ke ViewPager2
        binding.viewPager.adapter = JanjiTabsAdapter(this)

        // 2. Hubungkan TabLayout dan ViewPager2, atur judul + ikon setiap tab
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Semua"
                    tab.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_janji)
                }
                1 -> {
                    tab.text = "Menunggu"
                    tab.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_info_outline)
                }
                2 -> {
                    tab.text = "Terkonfirmasi"
                    tab.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_check_circle)
                }
            }
        }.attach()

        // Setelah kirim bukti pembayaran, langsung buka tab Menunggu
        if (fromPayment) binding.viewPager.setCurrentItem(1, false)
    }

    override fun onResume() {
        super.onResume()
        requireActivity().setLightStatusBar(true)
        updateBadge()
    }

    /** Badge angka di tab Menunggu = jumlah janji temu yang masih menunggu. */
    private fun updateBadge() {
        val tabMenunggu = binding.tabLayout.getTabAt(1) ?: return
        val waiting = repository.getAll().count { it.status.isWaiting }
        if (waiting > 0) {
            val badge = tabMenunggu.getOrCreateBadge()
            badge.isVisible = true
            badge.number = waiting
            badge.backgroundColor = ContextCompat.getColor(requireContext(), R.color.color_warning)
        } else {
            tabMenunggu.removeBadge()
        }
    }

    /** Belum ada aplikasi admin klinik, jadi konfirmasi pembayaran disimulasikan dari sini. */
    private fun confirmSimulation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Simulasi Konfirmasi Klinik")
            .setMessage("Semua janji temu berstatus \"Menunggu Konfirmasi\" akan dikonfirmasi menjadi \"Terkonfirmasi\".")
            .setPositiveButton("Konfirmasi") { dialog, _ ->
                val count = repository.confirmAllWaiting()
                // Muat ulang isi semua tab yang sedang ada
                childFragmentManager.fragments
                    .filterIsInstance<JanjiListFragment>()
                    .forEach { it.reload() }
                updateBadge()
                val message = if (count == 0) "Tidak ada janji temu yang menunggu konfirmasi"
                else "$count janji temu berhasil dikonfirmasi"
                Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

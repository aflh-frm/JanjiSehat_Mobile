package com.example.janjisehat.profil

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.fragment.app.Fragment
import com.example.janjisehat.BaseActivity
import com.example.janjisehat.LoginActivity
import com.example.janjisehat.R
import com.example.janjisehat.data.SessionManager
import com.example.janjisehat.data.JanjiRepository
import com.example.janjisehat.data.StatusJanji
import com.example.janjisehat.databinding.FragmentProfilBinding
import com.example.janjisehat.databinding.ItemProfileMenuBinding
import com.example.janjisehat.onboarding.OnboardingActivity
import com.example.janjisehat.util.applySystemBarsPadding
import com.example.janjisehat.util.initials
import com.example.janjisehat.util.setLightStatusBar
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Profil Pasien: data dari SharedPreferences (P6), menu ke WebView (P5),
 * tutorial (P9), dan Logout dengan AlertDialog (P4/P6).
 */
class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.applySystemBarsPadding(bottom = false)
        session = SessionManager(requireContext())

        binding.tvAvatar.text = session.currentName.initials()
        binding.tvName.text = session.currentName
        binding.tvEmail.text = session.currentEmail.orEmpty()
        binding.tvRole.text = session.currentRole.uppercase()

        setupMenu(binding.menuJanji, R.drawable.ic_janji, "Janji Saya") {
            (requireActivity() as BaseActivity).openTab(R.id.nav_janji)
        }
        setupMenu(binding.menuFavorit, R.drawable.ic_favorite_border, "Dokter Favorit") {
            startActivity(Intent(requireContext(), FavoritActivity::class.java))
        }
        setupMenu(binding.menuTutorial, R.drawable.ic_book, "Lihat Tutorial Aplikasi") {
            val intent = Intent(requireContext(), OnboardingActivity::class.java)
            intent.putExtra(OnboardingActivity.EXTRA_FROM_PROFILE, true)
            startActivity(intent)
        }
        setupMenu(binding.menuFaq, R.drawable.ic_help, "FAQ / Pertanyaan Umum") {
            startActivity(Intent(requireContext(), FaqActivity::class.java))
        }
        setupMenu(binding.menuBantuan, R.drawable.ic_explore, "Pusat Bantuan") {
            val intent = Intent(requireContext(), WebPageActivity::class.java)
            intent.putExtra(WebPageActivity.EXTRA_TITLE, "Pusat Bantuan")
            intent.putExtra(WebPageActivity.EXTRA_URL, "https://pcr.ac.id")
            startActivity(intent)
        }
        setupMenu(binding.menuTentang, R.drawable.ic_info_outline, "Tentang JanjiSehat") {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Tentang JanjiSehat")
                .setMessage(
                    "JanjiSehat adalah aplikasi janji temu dokter: cari dokter dan jadwal praktik, " +
                        "buat janji temu, bayar biaya konsultasi, dan dapatkan kartu antrean QR.\n\nVersi 1.0"
                )
                .setPositiveButton("Tutup") { dialog, _ -> dialog.dismiss() }
                .show()
        }

        binding.btnLogout.setOnClickListener { confirmLogout() }
    }

    override fun onResume() {
        super.onResume()
        requireActivity().setLightStatusBar(false)
        val janjiList = JanjiRepository(requireContext()).getAll()
        binding.tvStatTotal.text = janjiList.size.toString()
        binding.tvStatRegistered.text = janjiList.count { it.status == StatusJanji.TERKONFIRMASI }.toString()
        binding.tvStatWaiting.text = janjiList.count { it.status.isWaiting }.toString()
    }

    private fun setupMenu(
        item: ItemProfileMenuBinding,
        @DrawableRes icon: Int,
        title: String,
        onClick: () -> Unit
    ) {
        item.imgIcon.setImageResource(icon)
        item.tvTitle.text = title
        item.root.setOnClickListener { onClick() }
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Keluar")
            .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
            .setPositiveButton("Ya") { dialog, _ ->
                session.logout() // hapus data sesi di SharedPreferences
                dialog.dismiss()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

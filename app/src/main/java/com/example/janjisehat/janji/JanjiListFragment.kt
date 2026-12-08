package com.example.janjisehat.janji

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.example.janjisehat.BaseActivity
import com.example.janjisehat.DetailDokterActivity
import com.example.janjisehat.R
import com.example.janjisehat.data.JanjiRepository
import com.example.janjisehat.data.StatusJanji
import com.example.janjisehat.databinding.FragmentJanjiListBinding
import com.example.janjisehat.pembayaran.PembayaranActivity

/**
 * Isi satu tab di Janji Saya. Daftar janji temu tetap memakai ListView + Custom Adapter
 * (JanjiAdapter) sebagai bukti penerapan materi ListView.
 */
class JanjiListFragment : Fragment() {

    private var _binding: FragmentJanjiListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: JanjiAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJanjiListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = JanjiAdapter(
            requireContext(),
            onPay = { janji -> openWithJanji(PembayaranActivity::class.java, janji.code) },
            onOpenJanji = { janji -> openWithJanji(BuktiJanjiActivity::class.java, janji.code) },
            onOpenDokter = { janji ->
                val intent = Intent(requireContext(), DetailDokterActivity::class.java)
                intent.putExtra(DetailDokterActivity.EXTRA_DOKTER_ID, janji.dokterId)
                startActivity(intent)
            }
        )
        binding.listJanji.adapter = adapter

        binding.btnExplore.setOnClickListener {
            (requireActivity() as BaseActivity).openTab(R.id.nav_jelajah)
        }
    }

    override fun onResume() {
        super.onResume()
        // Dimuat ulang karena status janji temu bisa berubah setelah pembayaran / konfirmasi
        reload()
    }

    /** Memuat janji temu sesuai filter tab ini. */
    fun reload() {
        if (_binding == null) return
        val all = JanjiRepository(requireContext()).getAll()
        val filtered = when (requireArguments().getString(ARG_FILTER)) {
            FILTER_MENUNGGU -> all.filter { it.status.isWaiting }
            FILTER_TERKONFIRMASI -> all.filter { it.status == StatusJanji.TERKONFIRMASI }
            else -> all
        }
        adapter.submit(filtered)
        binding.layoutEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openWithJanji(target: Class<*>, code: String) {
        val intent = Intent(requireContext(), target)
        intent.putExtra(DetailDokterActivity.EXTRA_KODE_JANJI, code)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_FILTER = "filter"
        const val FILTER_SEMUA = "semua"
        const val FILTER_MENUNGGU = "menunggu"
        const val FILTER_TERKONFIRMASI = "terkonfirmasi"

        fun newInstance(filter: String) = JanjiListFragment().apply {
            arguments = bundleOf(ARG_FILTER to filter)
        }
    }
}

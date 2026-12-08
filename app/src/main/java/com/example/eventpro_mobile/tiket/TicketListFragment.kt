package com.example.eventpro_mobile.tiket

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.example.eventpro_mobile.BaseActivity
import com.example.eventpro_mobile.DetailActivity
import com.example.eventpro_mobile.R
import com.example.eventpro_mobile.data.TicketRepository
import com.example.eventpro_mobile.data.TicketStatus
import com.example.eventpro_mobile.databinding.FragmentTicketListBinding
import com.example.eventpro_mobile.pembayaran.PembayaranActivity

/**
 * Isi satu tab di Tiket Saya. Daftar tiket tetap memakai ListView + Custom Adapter
 * (TicketAdapter) sebagai bukti penerapan materi ListView.
 */
class TicketListFragment : Fragment() {

    private var _binding: FragmentTicketListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: TicketAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTicketListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TicketAdapter(
            requireContext(),
            onPay = { ticket -> openWithTicket(PembayaranActivity::class.java, ticket.code) },
            onOpenTicket = { ticket -> openWithTicket(ETiketActivity::class.java, ticket.code) },
            onOpenEvent = { ticket ->
                val intent = Intent(requireContext(), DetailActivity::class.java)
                intent.putExtra(DetailActivity.EXTRA_EVENT_ID, ticket.eventId)
                startActivity(intent)
            }
        )
        binding.listTickets.adapter = adapter

        binding.btnExplore.setOnClickListener {
            (requireActivity() as BaseActivity).openTab(R.id.nav_jelajah)
        }
    }

    override fun onResume() {
        super.onResume()
        // Dimuat ulang karena status tiket bisa berubah setelah pembayaran / konfirmasi
        reload()
    }

    /** Memuat tiket sesuai filter tab ini. */
    fun reload() {
        if (_binding == null) return
        val all = TicketRepository(requireContext()).getAll()
        val filtered = when (requireArguments().getString(ARG_FILTER)) {
            FILTER_MENUNGGU -> all.filter { it.status.isWaiting }
            FILTER_TERDAFTAR -> all.filter { it.status == TicketStatus.TERDAFTAR }
            else -> all
        }
        adapter.submit(filtered)
        binding.layoutEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openWithTicket(target: Class<*>, code: String) {
        val intent = Intent(requireContext(), target)
        intent.putExtra(DetailActivity.EXTRA_TICKET_CODE, code)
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
        const val FILTER_TERDAFTAR = "terdaftar"

        fun newInstance(filter: String) = TicketListFragment().apply {
            arguments = bundleOf(ARG_FILTER to filter)
        }
    }
}

package com.example.janjisehat.janji

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.example.janjisehat.data.DokterRepository
import com.example.janjisehat.data.JanjiTemu
import com.example.janjisehat.data.StatusJanji
import com.example.janjisehat.databinding.ItemJanjiBinding
import com.example.janjisehat.util.applyStatusBadge
import com.example.janjisehat.util.loadFotoDokter
import com.example.janjisehat.util.toRupiah

/**
 * Custom Adapter daftar janji temu. Tombol aksi menyesuaikan status:
 * Menunggu Pembayaran / Ditolak -> Bayar Sekarang, Terkonfirmasi -> Kartu Antrean.
 */
class JanjiAdapter(
    context: Context,
    private val onPay: (JanjiTemu) -> Unit,
    private val onOpenJanji: (JanjiTemu) -> Unit,
    private val onOpenDokter: (JanjiTemu) -> Unit
) : ArrayAdapter<JanjiTemu>(context, 0, mutableListOf()) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = if (convertView == null) {
            ItemJanjiBinding.inflate(LayoutInflater.from(context), parent, false).also {
                it.root.tag = it
            }
        } else {
            convertView.tag as ItemJanjiBinding
        }

        val janji = getItem(position) ?: return binding.root
        val dokter = DokterRepository.getById(janji.dokterId) ?: return binding.root

        binding.imgDokter.loadFotoDokter(dokter.imageUrl)
        binding.tvTitle.text = dokter.title
        binding.tvLocation.text = dokter.location
        binding.tvDate.text = dokter.shortDate
        binding.tvPrice.text = dokter.price.toRupiah()
        binding.tvStatus.applyStatusBadge(janji.status)

        val status = janji.status
        binding.btnPay.visibility =
            if (status == StatusJanji.MENUNGGU_PEMBAYARAN || status == StatusJanji.DITOLAK) View.VISIBLE else View.GONE
        binding.btnPay.text = if (status == StatusJanji.DITOLAK) "Upload Ulang" else "Bayar Sekarang"
        binding.btnDownload.visibility = if (status == StatusJanji.TERKONFIRMASI) View.VISIBLE else View.GONE
        binding.tvNote.visibility = if (status == StatusJanji.MENUNGGU_KONFIRMASI) View.VISIBLE else View.GONE

        binding.btnPay.setOnClickListener { onPay(janji) }
        binding.btnDownload.setOnClickListener { onOpenJanji(janji) }
        binding.root.setOnClickListener {
            if (status == StatusJanji.TERKONFIRMASI) onOpenJanji(janji) else onOpenDokter(janji)
        }
        return binding.root
    }

    fun submit(janjiList: List<JanjiTemu>) {
        clear()
        addAll(janjiList)
        notifyDataSetChanged()
    }
}

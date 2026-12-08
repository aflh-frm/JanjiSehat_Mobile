package com.example.janjisehat.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.janjisehat.data.Dokter
import com.example.janjisehat.databinding.ItemDokterCardBinding
import com.example.janjisehat.util.loadFotoDokter
import com.example.janjisehat.util.toRupiah

/**
 * Adapter RecyclerView horizontal untuk kartu "Jadwal Dokter Terdekat" di Beranda (materi Pertemuan 10).
 */
class DokterCardAdapter(
    private val dokterList: List<Dokter>,
    private val onItemClick: (Dokter) -> Unit
) : RecyclerView.Adapter<DokterCardAdapter.DokterCardViewHolder>() {

    inner class DokterCardViewHolder(val binding: ItemDokterCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DokterCardViewHolder {
        val binding = ItemDokterCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DokterCardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DokterCardViewHolder, position: Int) {
        val item = dokterList[position]
        with(holder.binding) {
            imgDokter.loadFotoDokter(item.imageUrl)
            tvCategory.text = item.category
            tvDate.text = item.shortDate
            tvTitle.text = item.title
            tvLocation.text = item.location
            tvPrice.text = item.price.toRupiah()
            root.setOnClickListener { onItemClick(item) }
            btnDaftar.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = dokterList.size
}

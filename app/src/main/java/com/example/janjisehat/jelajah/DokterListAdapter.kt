package com.example.janjisehat.jelajah

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.janjisehat.data.Dokter
import com.example.janjisehat.databinding.ItemDokterListBinding
import com.example.janjisehat.util.loadFotoDokter
import com.example.janjisehat.util.toRupiah

/**
 * Adapter RecyclerView untuk daftar dokter di halaman Jelajah (materi Pertemuan 10).
 * onCreateViewHolder membuat baris, onBindViewHolder mengisi baris dengan data.
 */
class DokterListAdapter(
    private val onItemClick: (Dokter) -> Unit
) : RecyclerView.Adapter<DokterListAdapter.DokterViewHolder>() {

    private val dokterList = mutableListOf<Dokter>()

    // ViewHolder menyimpan binding satu baris agar tidak dicari ulang
    inner class DokterViewHolder(val binding: ItemDokterListBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DokterViewHolder {
        val binding = ItemDokterListBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DokterViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DokterViewHolder, position: Int) {
        val item = dokterList[position]
        with(holder.binding) {
            imgDokter.loadFotoDokter(item.imageUrl)
            tvCategory.text = item.category
            tvTitle.text = item.title
            tvDate.text = "${item.shortDate} • ${item.location}"
            tvPrice.text = item.price.toRupiah()
            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = dokterList.size

    fun submit(newList: List<Dokter>) {
        dokterList.clear()
        dokterList.addAll(newList)
        notifyDataSetChanged()
    }
}

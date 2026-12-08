package com.example.eventpro_mobile.catatan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.eventpro_mobile.R
import com.example.eventpro_mobile.data.model.Note
import com.example.eventpro_mobile.databinding.ItemCatatanBinding

class CatatanAdapter(
    private val onClick: (Note) -> Unit,
    private val onPin: (Note) -> Unit,
    private val onDelete: (Note) -> Unit
) : RecyclerView.Adapter<CatatanAdapter.CatatanViewHolder>() {

    private val notes = mutableListOf<Note>()

    class CatatanViewHolder(val binding: ItemCatatanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatatanViewHolder {
        val binding = ItemCatatanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CatatanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CatatanViewHolder, position: Int) {
        val note = notes[position]
        holder.binding.tvTitle.text = note.title
        holder.binding.tvContent.text = note.content
        holder.binding.tvPinned.isVisible = note.isPinned
        holder.binding.tvDate.text = "${note.category} • ${note.createAt?.take(10) ?: "Baru saja"}"

        val pinColor = if (note.isPinned) R.color.primary_blue else R.color.text_hint
        holder.binding.btnPin.setColorFilter(
            ContextCompat.getColor(holder.itemView.context, pinColor)
        )

        holder.binding.root.setOnClickListener { onClick(note) }
        holder.binding.btnPin.setOnClickListener { onPin(note) }
        holder.binding.btnDelete.setOnClickListener { onDelete(note) }
    }

    override fun getItemCount(): Int = notes.size

    fun updateNotes(newNotes: List<Note>) {
        notes.clear()
        notes.addAll(newNotes)
        notifyDataSetChanged()
    }
}





//package com.example.eventpro_mobile.catatan
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import androidx.core.content.ContextCompat
//import androidx.recyclerview.widget.RecyclerView
//import com.example.eventpro_mobile.R
//import com.example.eventpro_mobile.data.entity.NoteEntity
//import com.example.eventpro_mobile.databinding.ItemCatatanBinding
//import com.google.android.material.dialog.MaterialAlertDialogBuilder
//import java.text.SimpleDateFormat
//import java.util.Date
//import java.util.Locale
//
///**
// * Adapter RecyclerView untuk daftar catatan (materi P10 + P12).
// * Adapter tidak memanggil DAO; aksi diteruskan ke Fragment lewat callback.
// */
//class CatatanAdapter(
//    private val notes: List<NoteEntity>,
//    private val onClick: (NoteEntity) -> Unit,
//    private val onPin: (NoteEntity) -> Unit,
//    private val onDelete: (NoteEntity) -> Unit
//) : RecyclerView.Adapter<CatatanAdapter.NoteViewHolder>() {
//
//    private val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
//
//    class NoteViewHolder(val binding: ItemCatatanBinding) :
//        RecyclerView.ViewHolder(binding.root)
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
//        val binding = ItemCatatanBinding.inflate(
//            LayoutInflater.from(parent.context), parent, false
//        )
//        return NoteViewHolder(binding)
//    }
//
//    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
//        val note = notes[position]
//        val context = holder.itemView.context
//        with(holder.binding) {
//            tvTitle.text = note.title
//            tvContent.text = note.content
//            tvDate.text = dateFormat.format(Date(note.createdAt))
//            tvPinned.visibility = if (note.isPinned) View.VISIBLE else View.GONE
//            btnPin.imageTintList = ContextCompat.getColorStateList(
//                context, if (note.isPinned) R.color.primary_blue else R.color.text_hint
//            )
//
//            root.setOnClickListener { onClick(note) }
//            btnPin.setOnClickListener { onPin(note) }
//            btnDelete.setOnClickListener {
//                MaterialAlertDialogBuilder(context)
//                    .setTitle("Hapus Catatan")
//                    .setMessage("Yakin ingin menghapus catatan \"${note.title}\"?")
//                    .setPositiveButton("Ya") { _, _ -> onDelete(note) }
//                    .setNegativeButton("Batal", null)
//                    .show()
//            }
//        }
//    }
//
//    override fun getItemCount(): Int = notes.size
//}

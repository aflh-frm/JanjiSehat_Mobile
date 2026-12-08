package com.example.eventpro_mobile.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.eventpro_mobile.data.Event
import com.example.eventpro_mobile.databinding.ItemEventCardBinding
import com.example.eventpro_mobile.util.loadEventImage
import com.example.eventpro_mobile.util.toRupiah

/**
 * Adapter RecyclerView horizontal untuk kartu "Event Terbaru" di Beranda (materi Pertemuan 10).
 */
class EventCardAdapter(
    private val eventList: List<Event>,
    private val onItemClick: (Event) -> Unit
) : RecyclerView.Adapter<EventCardAdapter.EventCardViewHolder>() {

    inner class EventCardViewHolder(val binding: ItemEventCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventCardViewHolder {
        val binding = ItemEventCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return EventCardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventCardViewHolder, position: Int) {
        val item = eventList[position]
        with(holder.binding) {
            imgEvent.loadEventImage(item.imageUrl)
            tvCategory.text = item.category
            tvDate.text = item.shortDate
            tvTitle.text = item.title
            tvLocation.text = item.location
            tvPrice.text = item.price.toRupiah()
            root.setOnClickListener { onItemClick(item) }
            btnDaftar.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = eventList.size
}

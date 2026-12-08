package com.example.eventpro_mobile.tiket

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class TiketTabsAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    // Jumlah total tab, harus sama dengan jumlah case di createFragment()
    override fun getItemCount(): Int = 3

    // Menentukan Fragment yang ditampilkan berdasarkan posisi tab
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TicketListFragment.newInstance(TicketListFragment.FILTER_SEMUA)
            1 -> TicketListFragment.newInstance(TicketListFragment.FILTER_MENUNGGU)
            2 -> TicketListFragment.newInstance(TicketListFragment.FILTER_TERDAFTAR)
            else -> throw IllegalStateException("Posisi tidak valid")
        }
    }
}

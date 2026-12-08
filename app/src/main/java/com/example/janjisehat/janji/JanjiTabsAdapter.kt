package com.example.janjisehat.janji

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class JanjiTabsAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    // Jumlah total tab, harus sama dengan jumlah case di createFragment()
    override fun getItemCount(): Int = 3

    // Menentukan Fragment yang ditampilkan berdasarkan posisi tab
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> JanjiListFragment.newInstance(JanjiListFragment.FILTER_SEMUA)
            1 -> JanjiListFragment.newInstance(JanjiListFragment.FILTER_MENUNGGU)
            2 -> JanjiListFragment.newInstance(JanjiListFragment.FILTER_TERKONFIRMASI)
            else -> throw IllegalStateException("Posisi tidak valid")
        }
    }
}

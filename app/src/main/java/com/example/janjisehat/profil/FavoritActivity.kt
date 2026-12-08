package com.example.janjisehat.profil

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.janjisehat.DetailDokterActivity
import com.example.janjisehat.R
import com.example.janjisehat.data.Dokter
import com.example.janjisehat.data.DokterRepository
import com.example.janjisehat.data.SessionManager
import com.example.janjisehat.databinding.ActivityFavoritBinding
import com.example.janjisehat.util.applySystemBarsPadding
import com.example.janjisehat.util.setLightStatusBar

/**
 * Daftar dokter favorit.
 * Materi ListView: ArrayAdapter + layout bawaan android.R.layout.simple_list_item_1.
 */
class FavoritActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritBinding
    private var favoriteDokter: List<Dokter> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("onCreate", "FavoritActivity dibuat")
        enableEdgeToEdge()
        binding = ActivityFavoritBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()
        setLightStatusBar(true)

        // Toolbar sebagai Action Bar (materi P5)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Dokter Favorit"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        // Aksi saat item di-list diklik
        binding.listFavorit.setOnItemClickListener { _, _, position, _ ->
            val selected = favoriteDokter[position]
            val intent = Intent(this, DetailDokterActivity::class.java)
            intent.putExtra(DetailDokterActivity.EXTRA_DOKTER_ID, selected.id)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        // Dimuat ulang karena favorit bisa berubah dari halaman detail
        loadFavorites()
    }

    private fun loadFavorites() {
        val session = SessionManager(this)
        favoriteDokter = DokterRepository.getAll().filter { session.isFavorite(it.id) }
        val dataList = favoriteDokter.map { it.title }

        // Adapter penghubung dataList dengan layout simple_list_item_1
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            dataList
        )
        binding.listFavorit.adapter = adapter

        binding.tvEmpty.visibility = if (dataList.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

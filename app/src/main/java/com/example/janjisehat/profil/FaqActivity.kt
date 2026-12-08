package com.example.janjisehat.profil

import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.SimpleAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.janjisehat.R
import com.example.janjisehat.databinding.ActivityFaqBinding
import com.example.janjisehat.util.applySystemBarsPadding
import com.example.janjisehat.util.setLightStatusBar
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * FAQ / Pertanyaan Umum.
 * Materi ListView: SimpleAdapter + layout bawaan android.R.layout.simple_list_item_2
 * (text1 = pertanyaan, text2 = jawaban singkat).
 */
class FaqActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFaqBinding

    // Data berbentuk list of map: key "title" dan "desc"
    private val dataListWithDesc = listOf(
        mapOf(
            "title" to "Bagaimana cara membuat janji temu?",
            "desc" to "Pilih dokter di Beranda atau Cari Dokter, buka profilnya, lalu tekan tombol Buat Janji Temu."
        ),
        mapOf(
            "title" to "Bagaimana cara membayar biaya konsultasi?",
            "desc" to "Transfer sesuai total tagihan ke rekening yang tertera, lalu unggah foto bukti transfer di halaman Pembayaran."
        ),
        mapOf(
            "title" to "Berapa lama pembayaran dikonfirmasi?",
            "desc" to "Pihak klinik akan memeriksa bukti transfer. Status janji berubah dari Menunggu Konfirmasi menjadi Terkonfirmasi."
        ),
        mapOf(
            "title" to "Di mana saya melihat kartu antrean?",
            "desc" to "Buka tab Janji, pilih janji berstatus Terkonfirmasi, lalu tekan Kartu Antrean."
        ),
        mapOf(
            "title" to "Apakah kartu antrean perlu dicetak?",
            "desc" to "Tidak perlu. Cukup tunjukkan QR code di aplikasi atau file PDF ke petugas pendaftaran."
        ),
        mapOf(
            "title" to "Bagaimana jika pembayaran ditolak?",
            "desc" to "Janji berstatus Ditolak bisa dibayar ulang dengan menekan tombol Upload Ulang di halaman Janji Saya."
        ),
        mapOf(
            "title" to "Bagaimana cara menyimpan dokter favorit?",
            "desc" to "Tekan ikon hati di halaman detail dokter. Daftar favorit ada di menu Profil > Dokter Favorit."
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("onCreate", "FaqActivity dibuat")
        enableEdgeToEdge()
        binding = ActivityFaqBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()
        setLightStatusBar(true)

        // Toolbar sebagai Action Bar (materi P5)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "FAQ"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        // SimpleAdapter: hubungkan key "title" & "desc" ke text1 & text2 milik simple_list_item_2
        val adapter = SimpleAdapter(
            this,
            dataListWithDesc,
            android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        binding.listFaq.adapter = adapter

        // Aksi saat item di-list diklik: tampilkan jawaban lengkap
        binding.listFaq.setOnItemClickListener { _, _, position, _ ->
            val selectedItem = dataListWithDesc[position]
            MaterialAlertDialogBuilder(this)
                .setTitle(selectedItem["title"])
                .setMessage(selectedItem["desc"])
                .setPositiveButton("Mengerti") { dialog, _ -> dialog.dismiss() }
                .show()
        }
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

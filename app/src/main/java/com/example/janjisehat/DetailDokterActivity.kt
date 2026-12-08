package com.example.janjisehat

import android.annotation.SuppressLint
import android.content.Intent
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.janjisehat.data.Dokter
import com.example.janjisehat.data.DokterRepository
import com.example.janjisehat.data.SessionManager
import com.example.janjisehat.data.JanjiTemu
import com.example.janjisehat.data.JanjiRepository
import com.example.janjisehat.data.StatusJanji
import com.example.janjisehat.databinding.ActivityDetailDokterBinding
import com.example.janjisehat.pembayaran.PembayaranActivity
import com.example.janjisehat.janji.BuktiJanjiActivity
import com.example.janjisehat.util.applySystemBarsPadding
import com.example.janjisehat.util.loadFotoDokter
import com.example.janjisehat.util.setLightStatusBar
import com.example.janjisehat.util.toRupiah
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.MapTileIndex
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.overlay.Marker
import java.io.File
import java.util.Locale

/**
 * 06 Detail Dokter (profil & jadwal praktik).
 * Materi: Intent getIntExtra (P4), NestedScrollView (P5), AlertDialog & Snackbar (P4), Glide.
 * Fitur tambahan: peta mini lokasi rumah sakit/klinik (osmdroid + Geocoder).
 */
class DetailDokterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailDokterBinding
    private lateinit var dokter: Dokter
    private lateinit var session: SessionManager
    private lateinit var janjiRepository: JanjiRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("onCreate", "DetailDokterActivity dibuat")
        enableEdgeToEdge()
        setupOsmdroid()
        binding = ActivityDetailDokterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.topBar.applySystemBarsPadding(bottom = false)
        binding.bottomBar.applySystemBarsPadding(top = false)
        setLightStatusBar(false)

        // Ambil id dokter yang dikirim lewat Intent
        val dokterId = intent.getIntExtra(EXTRA_DOKTER_ID, -1)
        val found = DokterRepository.getById(dokterId)
        if (found == null) {
            Toast.makeText(this, "Dokter tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        dokter = found
        session = SessionManager(this)
        janjiRepository = JanjiRepository(this)

        bindDokter()
        setupMap()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnShare.setOnClickListener { shareDokter() }
        binding.btnFavorite.setOnClickListener {
            val favorite = session.toggleFavorite(dokter.id)
            updateFavoriteIcon()
            val message = if (favorite) "Ditambahkan ke favorit" else "Dihapus dari favorit"
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).setAnchorView(binding.bottomBar).show()
        }
        binding.btnBuy.setOnClickListener { onBuyClicked() }
    }

    override fun onResume() {
        super.onResume()
        // Status janji temu bisa berubah setelah kembali dari halaman pembayaran
        if (::dokter.isInitialized) updateBuyButton()
        if (::binding.isInitialized) binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        if (::binding.isInitialized) binding.mapView.onPause()
    }

    // ================= Fitur tambahan: Peta Lokasi Praktik =================

    /** Konfigurasi osmdroid: user agent wajib diisi (aturan server OpenStreetMap) + folder cache tile. */
    private fun setupOsmdroid() {
        val config = Configuration.getInstance()
        config.load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        // User agent harus unik; nama paket "com.example..." / bawaan osmdroid diblokir server peta
        config.userAgentValue = "JanjiSehat/1.0 (Android; tugas Pemrograman Mobile)"
        config.osmdroidBasePath = File(cacheDir, "osmdroid")
        config.osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
    }

    /**
     * Pakai koordinat dari data dokter jika ada.
     * Jika kosong, cari koordinat dari nama lokasi dengan Geocoder (di background thread).
     * Jika tetap tidak ditemukan, peta disembunyikan.
     */
    private fun setupMap() {
        val lat = dokter.latitude
        val lng = dokter.longitude
        if (lat != null && lng != null) {
            showMap(lat, lng)
            return
        }
        if (!Geocoder.isPresent()) return

        lifecycleScope.launch {
            val address = withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    Geocoder(this@DetailDokterActivity, Locale.forLanguageTag("id-ID"))
                        .getFromLocationName("${dokter.location}, Pekanbaru, Riau", 1)
                        ?.firstOrNull()
                } catch (e: Exception) {
                    null
                }
            }
            if (address != null) showMap(address.latitude, address.longitude)
        }
    }

    /** Menampilkan peta OpenStreetMap dengan marker di lokasi praktik dokter. */
    @SuppressLint("ClickableViewAccessibility")
    private fun showMap(lat: Double, lng: Double) {
        val point = GeoPoint(lat, lng)
        binding.layoutMap.visibility = View.VISIBLE
        binding.mapView.apply {
            setTileSource(
                if (CARTO_API_KEY.isNotBlank()) CartoTileSource(CARTO_API_KEY) else TileSourceFactory.MAPNIK
            )
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(16.0)
            controller.setCenter(point)

            val marker = Marker(this).apply {
                position = point
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = dokter.location
                snippet = dokter.locationNote
            }
            overlays.clear()
            overlays.add(marker)
            invalidate()
            binding.tvMapAttribution.text =
                if (CARTO_API_KEY.isNotBlank()) "© OpenStreetMap contributors © CARTO" else "© OpenStreetMap contributors"

            // Saat peta digeser, NestedScrollView tidak ikut scroll
            setOnTouchListener { v, motion ->
                val releasing = motion.action == MotionEvent.ACTION_UP || motion.action == MotionEvent.ACTION_CANCEL
                v.parent.requestDisallowInterceptTouchEvent(!releasing)
                false
            }
        }
    }

    private fun bindDokter() {
        binding.imgHeader.loadFotoDokter(dokter.imageUrl)
        binding.tvCategory.text = dokter.category
        binding.tvTitle.text = dokter.title
        binding.tvHospital.text = dokter.hospital
        binding.tvDate.text = dokter.dayDate
        binding.tvTime.text = dokter.time
        binding.tvLocation.text = dokter.location
        binding.tvLocationNote.text = dokter.locationNote
        binding.tvQuota.text = "Kuota ${dokter.quota} pasien"
        binding.tvRemaining.text = if (dokter.remaining > 0) "Tersisa ${dokter.remaining} antrean" else "Antrean penuh"
        binding.tvDescription.text = dokter.description
        binding.tvPrice.text = dokter.price.toRupiah()
        updateFavoriteIcon()
    }

    private fun updateFavoriteIcon() {
        binding.btnFavorite.setImageResource(
            if (session.isFavorite(dokter.id)) R.drawable.ic_favorite else R.drawable.ic_favorite_border
        )
        // ic_favorite punya warna merah sendiri, jadi tint hanya untuk ikon outline
        binding.btnFavorite.imageTintList = if (session.isFavorite(dokter.id)) null
        else getColorStateList(R.color.text_primary)
    }

    private fun updateBuyButton() {
        val janji = janjiRepository.findByDokter(dokter.id)
        binding.btnBuy.isEnabled = true
        binding.btnBuy.text = when (janji?.status) {
            null -> if (dokter.isFree) "Buat Janji (BPJS)" else "Buat Janji Temu"
            StatusJanji.MENUNGGU_PEMBAYARAN, StatusJanji.DITOLAK -> "Bayar Sekarang"
            StatusJanji.MENUNGGU_KONFIRMASI -> {
                binding.btnBuy.isEnabled = false
                "Menunggu Konfirmasi"
            }
            StatusJanji.TERKONFIRMASI -> "Lihat Kartu Antrean"
        }
    }

    private fun onBuyClicked() {
        val janji = janjiRepository.findByDokter(dokter.id)
        if (janji != null) {
            openAlurJanji(janji)
            return
        }
        // Konfirmasi sebelum membuat janji temu (materi P4: AlertDialog)
        MaterialAlertDialogBuilder(this)
            .setTitle("Konfirmasi Janji Temu")
            .setMessage("Buat janji temu dengan ${dokter.title} pada ${dokter.dayDate}, ${dokter.time}?\nBiaya konsultasi: ${dokter.price.toRupiah()}")
            .setPositiveButton("Ya, Buat Janji") { dialog, _ ->
                dialog.dismiss()
                val janjiBaru = janjiRepository.create(dokter)
                if (dokter.isFree) {
                    Toast.makeText(this, "Janji temu berhasil dibuat! Kartu antrean sudah aktif.", Toast.LENGTH_SHORT).show()
                }
                openAlurJanji(janjiBaru)
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun openAlurJanji(janji: JanjiTemu) {
        val target = when (janji.status) {
            StatusJanji.TERKONFIRMASI -> BuktiJanjiActivity::class.java
            StatusJanji.MENUNGGU_KONFIRMASI -> return
            else -> PembayaranActivity::class.java
        }
        val intent = Intent(this, target)
        intent.putExtra(EXTRA_KODE_JANJI, janji.code)
        startActivity(intent)
    }

    private fun shareDokter() {
        val text = "Jadwal praktik ${dokter.title} (${dokter.category})\n${dokter.dayDate}, ${dokter.time}\n" +
            "${dokter.hospital}\nBiaya: ${dokter.price.toRupiah()}\n\nBuat janji temu lewat aplikasi JanjiSehat."
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Bagikan jadwal dokter"))
    }

    companion object {
        const val EXTRA_DOKTER_ID = "dokter_id"
        const val EXTRA_KODE_JANJI = "kode_janji"

        /**
         * API key CARTO (gratis, minta di https://carto.com/basemaps/apikey — dikirim ke email).
         * Kosong = pakai server OpenStreetMap langsung.
         */
        private const val CARTO_API_KEY = "cb1_5mir_1_ae29c5b85ac583e42600b770"
    }
}

/** Tile CARTO Voyager: URL-nya butuh parameter ?key= di belakang. */
private class CartoTileSource(private val apiKey: String) : OnlineTileSourceBase(
    "CartoVoyagerKey", 0, 20, 256, ".png",
    arrayOf("https://basemaps.cartocdn.com/rastertiles/voyager/"),
    "© OpenStreetMap contributors © CARTO"
) {
    override fun getTileURLString(pMapTileIndex: Long): String =
        baseUrl + MapTileIndex.getZoom(pMapTileIndex) + "/" + MapTileIndex.getX(pMapTileIndex) +
            "/" + MapTileIndex.getY(pMapTileIndex) + mImageFilenameEnding + "?key=" + apiKey
}

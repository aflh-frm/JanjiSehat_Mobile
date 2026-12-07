package com.example.eventpro_mobile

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
import com.example.eventpro_mobile.data.Event
import com.example.eventpro_mobile.data.EventRepository
import com.example.eventpro_mobile.data.SessionManager
import com.example.eventpro_mobile.data.Ticket
import com.example.eventpro_mobile.data.TicketRepository
import com.example.eventpro_mobile.data.TicketStatus
import com.example.eventpro_mobile.databinding.ActivityDetailBinding
import com.example.eventpro_mobile.pembayaran.PembayaranActivity
import com.example.eventpro_mobile.tiket.ETiketActivity
import com.example.eventpro_mobile.util.applySystemBarsPadding
import com.example.eventpro_mobile.util.loadEventImage
import com.example.eventpro_mobile.util.setLightStatusBar
import com.example.eventpro_mobile.util.toRupiah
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
 * 06 Detail Event.
 * Materi: Intent getIntExtra (P4), NestedScrollView (P5), AlertDialog & Snackbar (P4), Glide.
 * Fitur tambahan: peta mini lokasi event (osmdroid + Geocoder).
 */
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var event: Event
    private lateinit var session: SessionManager
    private lateinit var ticketRepository: TicketRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("onCreate", "DetailActivity dibuat")
        enableEdgeToEdge()
        setupOsmdroid()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.topBar.applySystemBarsPadding(bottom = false)
        binding.bottomBar.applySystemBarsPadding(top = false)
        setLightStatusBar(false)

        // Ambil id event yang dikirim lewat Intent
        val eventId = intent.getIntExtra(EXTRA_EVENT_ID, -1)
        val found = EventRepository.getById(eventId)
        if (found == null) {
            Toast.makeText(this, "Event tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        event = found
        session = SessionManager(this)
        ticketRepository = TicketRepository(this)

        bindEvent()
        setupMap()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnShare.setOnClickListener { shareEvent() }
        binding.btnFavorite.setOnClickListener {
            val favorite = session.toggleFavorite(event.id)
            updateFavoriteIcon()
            val message = if (favorite) "Ditambahkan ke favorit" else "Dihapus dari favorit"
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).setAnchorView(binding.bottomBar).show()
        }
        binding.btnBuy.setOnClickListener { onBuyClicked() }
    }

    override fun onResume() {
        super.onResume()
        // Status tiket bisa berubah setelah kembali dari halaman pembayaran
        if (::event.isInitialized) updateBuyButton()
        if (::binding.isInitialized) binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        if (::binding.isInitialized) binding.mapView.onPause()
    }

    // ================= Fitur tambahan: Peta Lokasi Event =================

    /** Konfigurasi osmdroid: user agent wajib diisi (aturan server OpenStreetMap) + folder cache tile. */
    private fun setupOsmdroid() {
        val config = Configuration.getInstance()
        config.load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        // User agent harus unik; nama paket "com.example..." / bawaan osmdroid diblokir server peta
        config.userAgentValue = "EventProMobile/1.0 (Android; tugas Pemrograman Mobile)"
        config.osmdroidBasePath = File(cacheDir, "osmdroid")
        config.osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
    }

    /**
     * Pakai koordinat dari data event jika ada.
     * Jika kosong, cari koordinat dari nama lokasi dengan Geocoder (di background thread).
     * Jika tetap tidak ditemukan, peta disembunyikan.
     */
    private fun setupMap() {
        val lat = event.latitude
        val lng = event.longitude
        if (lat != null && lng != null) {
            showMap(lat, lng)
            return
        }
        if (!Geocoder.isPresent()) return

        lifecycleScope.launch {
            val address = withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    Geocoder(this@DetailActivity, Locale.forLanguageTag("id-ID"))
                        .getFromLocationName("${event.location}, Pekanbaru, Riau", 1)
                        ?.firstOrNull()
                } catch (e: Exception) {
                    null
                }
            }
            if (address != null) showMap(address.latitude, address.longitude)
        }
    }

    /** Menampilkan peta OpenStreetMap dengan marker di lokasi event. */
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
                title = event.location
                snippet = event.locationNote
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

    private fun bindEvent() {
        binding.imgHeader.loadEventImage(event.imageUrl)
        binding.tvCategory.text = event.category
        binding.tvTitle.text = event.title
        binding.tvOrganizer.text = "oleh ${event.organizer}"
        binding.tvDate.text = event.dayDate
        binding.tvTime.text = event.time
        binding.tvLocation.text = event.location
        binding.tvLocationNote.text = event.locationNote
        binding.iconLocation.setImageResource(if (event.isOnline) R.drawable.ic_videocam else R.drawable.ic_location)
        binding.tvQuota.text = "Kuota ${event.quota} peserta"
        binding.tvRemaining.text = "Tersisa ${event.remaining} kursi"
        binding.tvDescription.text = event.description
        binding.tvPrice.text = event.price.toRupiah()
        updateFavoriteIcon()
    }

    private fun updateFavoriteIcon() {
        binding.btnFavorite.setImageResource(
            if (session.isFavorite(event.id)) R.drawable.ic_favorite else R.drawable.ic_favorite_border
        )
        // ic_favorite punya warna merah sendiri, jadi tint hanya untuk ikon outline
        binding.btnFavorite.imageTintList = if (session.isFavorite(event.id)) null
        else getColorStateList(R.color.text_primary)
    }

    private fun updateBuyButton() {
        val ticket = ticketRepository.findByEvent(event.id)
        binding.btnBuy.isEnabled = true
        binding.btnBuy.text = when (ticket?.status) {
            null -> if (event.isFree) "Daftar Gratis" else "Beli Tiket"
            TicketStatus.MENUNGGU_PEMBAYARAN, TicketStatus.DITOLAK -> "Bayar Sekarang"
            TicketStatus.MENUNGGU_KONFIRMASI -> {
                binding.btnBuy.isEnabled = false
                "Menunggu Konfirmasi"
            }
            TicketStatus.TERDAFTAR -> "Lihat E-Tiket"
        }
    }

    private fun onBuyClicked() {
        val ticket = ticketRepository.findByEvent(event.id)
        if (ticket != null) {
            openTicketFlow(ticket)
            return
        }
        // Konfirmasi sebelum membuat tiket (materi P4: AlertDialog)
        MaterialAlertDialogBuilder(this)
            .setTitle("Konfirmasi Pendaftaran")
            .setMessage("Daftar ke \"${event.title}\" seharga ${event.price.toRupiah()}?")
            .setPositiveButton("Ya, Daftar") { dialog, _ ->
                dialog.dismiss()
                val newTicket = ticketRepository.create(event)
                if (event.isFree) {
                    Toast.makeText(this, "Pendaftaran berhasil! E-tiket sudah aktif.", Toast.LENGTH_SHORT).show()
                }
                openTicketFlow(newTicket)
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun openTicketFlow(ticket: Ticket) {
        val target = when (ticket.status) {
            TicketStatus.TERDAFTAR -> ETiketActivity::class.java
            TicketStatus.MENUNGGU_KONFIRMASI -> return
            else -> PembayaranActivity::class.java
        }
        val intent = Intent(this, target)
        intent.putExtra(EXTRA_TICKET_CODE, ticket.code)
        startActivity(intent)
    }

    private fun shareEvent() {
        val text = "Yuk ikut ${event.title}!\n${event.dayDate}, ${event.time}\n" +
            "${event.location}\nHarga: ${event.price.toRupiah()}\n\nDaftar lewat aplikasi EventPro."
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Bagikan event"))
    }

    companion object {
        const val EXTRA_EVENT_ID = "event_id"
        const val EXTRA_TICKET_CODE = "ticket_code"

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

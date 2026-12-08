package com.example.janjisehat.janji

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.janjisehat.DetailDokterActivity
import com.example.janjisehat.R
import com.example.janjisehat.data.Dokter
import com.example.janjisehat.data.DokterRepository
import com.example.janjisehat.data.SessionManager
import com.example.janjisehat.data.JanjiTemu
import com.example.janjisehat.data.JanjiRepository
import com.example.janjisehat.data.StatusJanji
import com.example.janjisehat.databinding.ActivityBuktiJanjiBinding
import com.example.janjisehat.util.applyStatusBadge
import com.example.janjisehat.util.applySystemBarsPadding
import com.example.janjisehat.util.setLightStatusBar
import com.example.janjisehat.util.toRupiah
import com.google.android.material.snackbar.Snackbar
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

/**
 * 09 Kartu Antrean: QR code (ZXing) + simpan sebagai PDF ke folder Download.
 * Hanya bisa dibuka untuk janji temu berstatus TERKONFIRMASI.
 */
class BuktiJanjiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBuktiJanjiBinding
    private lateinit var janji: JanjiTemu
    private lateinit var dokter: Dokter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("onCreate", "BuktiJanjiActivity dibuat")
        enableEdgeToEdge()
        binding = ActivityBuktiJanjiBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.content.applySystemBarsPadding()
        setLightStatusBar(false)

        val code = intent.getStringExtra(DetailDokterActivity.EXTRA_KODE_JANJI).orEmpty()
        val foundJanji = JanjiRepository(this).findByCode(code)
        val foundDokter = foundJanji?.let { DokterRepository.getById(it.dokterId) }
        if (foundJanji == null || foundDokter == null || foundJanji.status != StatusJanji.TERKONFIRMASI) {
            Toast.makeText(this, "Kartu antrean belum tersedia", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        janji = foundJanji
        dokter = foundDokter

        // Toolbar sebagai Action Bar (materi P5)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Kartu Antrean"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        val session = SessionManager(this)
        binding.tvStatus.applyStatusBadge(janji.status)
        binding.tvTitle.text = dokter.title
        binding.tvDate.text = dokter.shortDate
        binding.tvTime.text = dokter.time
        binding.tvLocation.text = dokter.location
        binding.tvPrice.text = dokter.price.toRupiah()
        binding.tvCode.text = janji.code
        binding.tvOwner.text = "${session.currentName} • ${session.currentEmail.orEmpty()}"
        binding.imgQr.setImageBitmap(generateQrCode("${janji.code}|${dokter.id}|${session.currentEmail}", 600))

        binding.btnDownload.setOnClickListener { savePdf() }
    }

    // Option menu di Toolbar (materi P5: onCreateOptionsMenu)
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_bukti_janji, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_share -> {
                shareJanji()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /** Membuat bitmap QR Code hitam-putih dari teks. */
    private fun generateQrCode(text: String, size: Int): Bitmap {
        val matrix = QRCodeWriter().encode(
            text, BarcodeFormat.QR_CODE, size, size, mapOf(EncodeHintType.MARGIN to 1)
        )
        val pixels = IntArray(size * size) { index ->
            if (matrix.get(index % size, index / size)) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    /** Menggambar kartu antrean ke PdfDocument lalu menyimpannya ke Download/JanjiSehat. */
    private fun savePdf() {
        val card = binding.cardJanji
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(card.width, card.height, 1).create()
        val page = pdf.startPage(pageInfo)
        page.canvas.drawColor(Color.WHITE)
        card.draw(page.canvas)
        pdf.finishPage(page)

        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, "Kartu-Antrean-${janji.code}.pdf")
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/JanjiSehat")
        }

        try {
            val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Gagal membuat file")
            contentResolver.openOutputStream(uri)?.use { pdf.writeTo(it) }
            Snackbar.make(binding.root, "Kartu antrean tersimpan di Download/JanjiSehat", Snackbar.LENGTH_LONG)
                .setAction("Buka") { openPdf(uri) }
                .show()
        } catch (e: Exception) {
            Snackbar.make(binding.root, "Gagal menyimpan PDF: ${e.message}", Snackbar.LENGTH_LONG).show()
        } finally {
            pdf.close()
        }
    }

    private fun openPdf(uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Tidak ada aplikasi pembuka PDF", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareJanji() {
        val text = "Kartu Antrean JanjiSehat\n${dokter.title}\n${dokter.dayDate}, ${dokter.time}\n" +
            "${dokter.hospital}\nNomor janji: ${janji.code}"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Bagikan kartu antrean"))
    }
}

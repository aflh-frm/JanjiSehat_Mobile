package com.example.janjisehat.pembayaran

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.janjisehat.BaseActivity
import com.example.janjisehat.DetailDokterActivity
import com.example.janjisehat.R
import com.example.janjisehat.data.Dokter
import com.example.janjisehat.data.DokterRepository
import com.example.janjisehat.data.JanjiTemu
import com.example.janjisehat.data.JanjiRepository
import com.example.janjisehat.data.StatusJanji
import com.example.janjisehat.databinding.ActivityPembayaranBinding
import com.example.janjisehat.util.applySystemBarsPadding
import com.example.janjisehat.util.loadFotoDokter
import com.example.janjisehat.util.setLightStatusBar
import com.example.janjisehat.util.toRupiah
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/**
 * 08 Pembayaran Biaya Konsultasi: transfer manual + upload bukti.
 * Materi: CoordinatorLayout/AppBarLayout (P5), Intent extra (P4), AlertDialog & Snackbar (P4).
 */
class PembayaranActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPembayaranBinding
    private lateinit var repository: JanjiRepository
    private lateinit var janji: JanjiTemu
    private lateinit var dokter: Dokter
    private var proofUri: Uri? = null

    // Memilih foto dari galeri / file manager tanpa perlu izin penyimpanan
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onImagePicked(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.e("onCreate", "PembayaranActivity dibuat")
        enableEdgeToEdge()
        binding = ActivityPembayaranBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.appBar.applySystemBarsPadding(bottom = false)
        binding.scrollContent.applySystemBarsPadding(top = false)
        setLightStatusBar(true)

        repository = JanjiRepository(this)
        val code = intent.getStringExtra(DetailDokterActivity.EXTRA_KODE_JANJI).orEmpty()
        val foundJanji = repository.findByCode(code)
        val foundDokter = foundJanji?.let { DokterRepository.getById(it.dokterId) }
        if (foundJanji == null || foundDokter == null) {
            Toast.makeText(this, "Data janji temu tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        janji = foundJanji
        dokter = foundDokter

        // Toolbar sebagai Action Bar (materi P5)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Pembayaran Konsultasi"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }
        binding.btnCancel.setOnClickListener { finish() }

        binding.imgDokter.loadFotoDokter(dokter.imageUrl)
        binding.tvTitle.text = dokter.title
        binding.tvSchedule.text = "${dokter.shortDate} • ${dokter.location}"
        binding.tvTotal.text = dokter.price.toRupiah()
        binding.tvKodeJanji.text = "Kode: ${janji.code}"

        binding.btnCopy.setOnClickListener {
            val clipboard = getSystemService(ClipboardManager::class.java)
            val number = binding.tvAccountNumber.text.toString().replace(" ", "")
            clipboard.setPrimaryClip(ClipData.newPlainText("Nomor rekening", number))
            Snackbar.make(binding.root, "Nomor rekening disalin", Snackbar.LENGTH_SHORT).show()
        }

        binding.boxUpload.setOnClickListener { pickImage.launch("image/*") }

        binding.btnSubmit.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Kirim Bukti Pembayaran?")
                .setMessage("Pastikan nominal transfer ${dokter.price.toRupiah()} sudah sesuai.")
                .setPositiveButton("Kirim") { dialog, _ ->
                    dialog.dismiss()
                    submitProof()
                }
                .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    private fun onImagePicked(uri: Uri) {
        val size = contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0) else 0L
        } ?: 0L

        if (size > MAX_SIZE_BYTES) {
            Snackbar.make(binding.root, "Ukuran foto melebihi 2 MB, pilih foto lain", Snackbar.LENGTH_LONG).show()
            return
        }

        proofUri = uri
        Glide.with(this).load(uri).centerCrop().into(binding.imgProof)
        binding.imgProof.visibility = View.VISIBLE
        binding.tvChangePhoto.visibility = View.VISIBLE
        binding.layoutUploadEmpty.visibility = View.GONE
        binding.btnSubmit.isEnabled = true
    }

    private fun submitProof() {
        repository.updateStatus(janji.code, StatusJanji.MENUNGGU_KONFIRMASI, proofUri?.toString())

        // Kembali ke BaseActivity dan langsung buka tab Janji dengan banner sukses
        val intent = Intent(this, BaseActivity::class.java)
            .putExtra(BaseActivity.EXTRA_TAB, BaseActivity.TAB_JANJI)
            .putExtra(BaseActivity.EXTRA_JANJI_SUCCESS, true)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
        finish()
    }

    // Tombol back di Toolbar (materi P5: onOptionsItemSelected + android.R.id.home)
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    companion object {
        private const val MAX_SIZE_BYTES = 2L * 1024 * 1024
    }
}

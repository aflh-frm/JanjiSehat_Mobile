package com.example.eventpro_mobile.catatan

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.eventpro_mobile.R
import com.example.eventpro_mobile.data.api.RetrofitClient
import com.example.eventpro_mobile.databinding.ActivityCatatanFormBinding
import kotlinx.coroutines.launch

class CatatanFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityCatatanFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val isEdit = intent.hasExtra("id")
        val noteId = intent.getLongExtra("id", 0)
        val existingCategory = intent.getStringExtra("category") ?: "Umum"
        val existingPinned = intent.getBooleanExtra("is_pinned", false)

        binding.toolbar.title = if (isEdit) "Edit Catatan" else "Tambah Catatan"
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSaveNote.text = if (isEdit) "Update" else "Simpan"

        if (isEdit) {
            binding.etTitle.setText(intent.getStringExtra("title"))
            binding.etContent.setText(intent.getStringExtra("content"))
        }

        binding.btnSaveNote.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val content = binding.etContent.text.toString().trim()

            if (title.isBlank() || content.isBlank()) {
                Toast.makeText(this, "Isi judul dan catatan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = mapOf<String, Any>(
                "title" to title,
                "content" to content,
                "category" to existingCategory,
                "is_pinned" to existingPinned
            )

            binding.btnSaveNote.isEnabled = false
            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.service
                    val response = if (isEdit) {
                        api.editNote(RetrofitClient.API_KEY, "eq.$noteId", data)
                    } else {
                        api.addNote(RetrofitClient.API_KEY, data)
                    }

                    if (response.isSuccessful) {
                        finish()
                    } else {
                        Toast.makeText(
                            this@CatatanFormActivity,
                            "Gagal: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@CatatanFormActivity,
                        "Koneksi gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                } finally {
                    binding.btnSaveNote.isEnabled = true
                }
            }
        }
    }
}






//package com.example.eventpro_mobile.catatan
//
//import android.os.Bundle
//import android.util.Log
//import android.view.MenuItem
//import android.widget.Toast
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.lifecycle.lifecycleScope
//import com.example.eventpro_mobile.R
//import com.example.eventpro_mobile.data.AppDatabase
//import com.example.eventpro_mobile.data.entity.NoteEntity
//import com.example.eventpro_mobile.databinding.ActivityCatatanFormBinding
//import com.example.eventpro_mobile.util.applySystemBarsPadding
//import com.example.eventpro_mobile.util.setLightStatusBar
//import kotlinx.coroutines.launch
//
///**
// * Form tambah / edit catatan (materi Pertemuan 12: Room Database).
// * Tanpa EXTRA_NOTE_ID -> mode tambah (insert). Dengan EXTRA_NOTE_ID -> mode edit (update).
// */
//class CatatanFormActivity : AppCompatActivity() {
//
//    private lateinit var binding: ActivityCatatanFormBinding
//    private lateinit var db: AppDatabase
//    private var editingNote: NoteEntity? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        Log.e("onCreate", "CatatanFormActivity dibuat")
//        enableEdgeToEdge()
//        binding = ActivityCatatanFormBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//        binding.main.applySystemBarsPadding(includeIme = true)
//        setLightStatusBar(true)
//
//        db = AppDatabase.getInstance(this)
//        val noteId = intent.getIntExtra(EXTRA_NOTE_ID, -1)
//
//        // Toolbar sebagai Action Bar (materi P5)
//        setSupportActionBar(binding.toolbar)
//        supportActionBar?.apply {
//            title = if (noteId == -1) "Tambah Catatan" else "Edit Catatan"
//            setDisplayHomeAsUpEnabled(true)
//            setDisplayShowHomeEnabled(true)
//            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
//        }
//
//        if (noteId != -1) loadNote(noteId)
//
//        binding.btnSaveNote.setOnClickListener { saveNote() }
//    }
//
//    /** Mode edit: ambil catatan dari database lalu isi ke form. */
//    private fun loadNote(id: Int) {
//        lifecycleScope.launch {
//            val note = db.noteDao().getById(id)
//            if (note == null) {
//                Toast.makeText(this@CatatanFormActivity, "Catatan tidak ditemukan", Toast.LENGTH_SHORT).show()
//                finish()
//                return@launch
//            }
//            editingNote = note
//            binding.etTitle.setText(note.title)
//            binding.etContent.setText(note.content)
//            binding.btnSaveNote.text = "Simpan Perubahan"
//        }
//    }
//
//    private fun saveNote() {
//        val title = binding.etTitle.text.toString().trim()
//        val content = binding.etContent.text.toString().trim()
//
//        // Validasi: kedua kolom wajib diisi
//        binding.tilTitle.error = if (title.isBlank()) "Judul wajib diisi" else null
//        binding.tilContent.error = if (content.isBlank()) "Isi catatan wajib diisi" else null
//        if (title.isBlank() || content.isBlank()) {
//            Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        binding.btnSaveNote.isEnabled = false
//        lifecycleScope.launch {
//            try {
//                val current = editingNote
//                if (current == null) {
//                    db.noteDao().insert(NoteEntity(title = title, content = content))
//                    Toast.makeText(this@CatatanFormActivity, "Catatan disimpan", Toast.LENGTH_SHORT).show()
//                } else {
//                    db.noteDao().update(current.copy(title = title, content = content))
//                    Toast.makeText(this@CatatanFormActivity, "Catatan diperbarui", Toast.LENGTH_SHORT).show()
//                }
//                finish()
//            } catch (e: Exception) {
//                binding.btnSaveNote.isEnabled = true
//                Toast.makeText(this@CatatanFormActivity, "Gagal menyimpan catatan", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//
//    override fun onOptionsItemSelected(item: MenuItem): Boolean {
//        return when (item.itemId) {
//            android.R.id.home -> {
//                onBackPressedDispatcher.onBackPressed()
//                true
//            }
//            else -> super.onOptionsItemSelected(item)
//        }
//    }
//
//    companion object {
//        const val EXTRA_NOTE_ID = "note_id"
//    }
//}

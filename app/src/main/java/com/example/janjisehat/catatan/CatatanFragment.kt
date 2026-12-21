package com.example.janjisehat.catatan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.janjisehat.data.api.RetrofitClient
import com.example.janjisehat.data.model.Note
import com.example.janjisehat.databinding.FragmentCatatanBinding
import kotlinx.coroutines.launch

class CatatanFragment : Fragment() {

    private var _binding: FragmentCatatanBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: CatatanAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatatanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CatatanAdapter(
            onClick = { note -> openForm(note) },
            onPin = { note -> togglePin(note) },
            onDelete = { note -> confirmDelete(note) }
        )

        // GridLayoutManager: catatan tampil sebagai grid 2 kolom (materi Pertemuan 10)
        binding.rvNotes.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvNotes.adapter = adapter

        binding.fabAddNote.setOnClickListener { openForm() }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadNotes()
    }

    private fun openForm(note: Note? = null) {
        val intent = Intent(requireContext(), CatatanFormActivity::class.java)
        if (note != null) {
            intent.putExtra("id", note.id)
            intent.putExtra("title", note.title)
            intent.putExtra("content", note.content)
            intent.putExtra("category", note.category)
            intent.putExtra("is_pinned", note.isPinned)
        }
        startActivity(intent)
    }

    private fun loadNotes() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val notes = RetrofitClient.service.getNotes(RetrofitClient.API_KEY)
                if (_binding == null) return@launch
                adapter.updateNotes(notes)
                binding.tvCount.text = "${notes.size} catatan tersimpan"
                binding.layoutEmpty.isVisible = notes.isEmpty()
                binding.rvNotes.isVisible = notes.isNotEmpty()
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat catatan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun togglePin(note: Note) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.service.editNote(
                    RetrofitClient.API_KEY,
                    "eq.${note.id}",
                    mapOf("is_pinned" to !note.isPinned)
                )
                if (response.isSuccessful) loadNotes()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal mengubah pin", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmDelete(note: Note) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus catatan")
            .setMessage("Hapus catatan '${note.title}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteNote(
                            RetrofitClient.API_KEY,
                            "eq.${note.id}"
                        )
                        if (response.isSuccessful) loadNotes()
                        else Toast.makeText(requireContext(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }.show()
    }

    override fun onDestroyView() {
        binding.rvNotes.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
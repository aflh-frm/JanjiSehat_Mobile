package com.example.janjisehat.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Materi Pertemuan 12 (Room): Entity = satu baris di tabel "notes".
 * Dipakai untuk fitur Catatan Saya (catatan persiapan dokter).
 */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    // Kolom tambahan versi 2 (contoh migrasi 1 -> 2)
    @ColumnInfo(defaultValue = "0")
    val isPinned: Boolean = false
)

package com.example.eventpro_mobile.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.eventpro_mobile.data.entity.NoteEntity

/**
 * Materi Pertemuan 12 (Room): DAO = pintu akses semua operasi data tabel notes.
 * Create = @Insert, Read = @Query, Update = @Update (pengayaan), Delete = @Delete.
 */
@Dao
interface NoteDao {
    // Catatan yang disematkan tampil paling atas, lalu yang terbaru
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, createdAt DESC")
    suspend fun getAll(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Int): NoteEntity?

    @Insert
    suspend fun insert(note: NoteEntity)

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)
}

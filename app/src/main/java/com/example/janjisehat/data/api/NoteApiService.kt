package com.example.janjisehat.data.api

import com.example.janjisehat.data.model.DokterRemote
import com.example.janjisehat.data.model.Note
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface NoteApiService {

    // ================= TABEL 1: mobile.note =================
    @Headers("Accept-Profile: mobile")
    @GET("note")
    suspend fun getNotes(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "is_pinned.desc,id.desc"
    ): List<Note>

    @Headers("Content-Profile: mobile")
    @POST("note")
    suspend fun addNote(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("note")
    suspend fun editNote(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("note")
    suspend fun deleteNote(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>

    // ================= TABEL 2: mobile.dokter =================
    @Headers("Accept-Profile: mobile")
    @GET("dokter")
    suspend fun getDokter(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.asc"
    ): List<DokterRemote>

    @Headers("Content-Profile: mobile")
    @POST("dokter")
    suspend fun addDokter(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>
}
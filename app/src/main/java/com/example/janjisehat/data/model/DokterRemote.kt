package com.example.janjisehat.data.model

import com.google.gson.annotations.SerializedName

/** Satu baris tabel mobile.dokter di Supabase. */
data class DokterRemote(
    val id: Long,
    val nama: String,
    val spesialis: String,
    @SerializedName("rumah_sakit")
    val rumahSakit: String,
    val lokasi: String,
    @SerializedName("tanggal_praktik")
    val tanggalPraktik: String,
    @SerializedName("jam_praktik")
    val jamPraktik: String? = null,
    val biaya: Long,
    val kuota: Int? = null,
    val profil: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

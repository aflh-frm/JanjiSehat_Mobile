package com.example.janjisehat.data

/**
 * Model data jadwal praktik dokter (data class sebagai model untuk adapter).
 */
data class Dokter(
    val id: Int,
    val title: String,         // nama dokter, contoh: "dr. Rina Amelia, Sp.A"
    val category: String,      // spesialisasi, contoh: "Dokter Anak"
    val hospital: String,      // rumah sakit / klinik tempat praktik
    val dayDate: String,       // contoh: "Senin, 15 Des 2026"
    val shortDate: String,     // contoh: "15 Des 2026"
    val time: String,          // jam praktik, contoh: "09:00 - 12:00 WIB"
    val location: String,      // alamat singkat / nama gedung
    val locationNote: String,  // keterangan kecil di bawah lokasi (poli, lantai, dll.)
    val quota: Int,            // kuota pasien per sesi
    val remaining: Int,        // sisa antrean
    val price: Int,            // biaya konsultasi, 0 berarti gratis (BPJS)
    val description: String,   // profil singkat dokter
    val imageUrl: String,
    val latitude: Double? = null,   // koordinat lokasi untuk peta (null = dicari otomatis lewat Geocoder)
    val longitude: Double? = null
) {
    val isFree: Boolean get() = price == 0
}

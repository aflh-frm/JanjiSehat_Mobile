package com.example.janjisehat.data

/**
 * Status janji temu:
 * Menunggu pembayaran / konfirmasi klinik -> Terkonfirmasi / Ditolak.
 */
enum class StatusJanji(val label: String) {
    MENUNGGU_PEMBAYARAN("Menunggu Pembayaran"),
    MENUNGGU_KONFIRMASI("Menunggu Konfirmasi"),
    TERKONFIRMASI("Terkonfirmasi"),
    DITOLAK("Ditolak");

    val isWaiting: Boolean
        get() = this == MENUNGGU_PEMBAYARAN || this == MENUNGGU_KONFIRMASI || this == DITOLAK
}

data class JanjiTemu(
    val code: String,          // nomor janji temu, contoh: JS-2026-00217
    val dokterId: Int,
    val status: StatusJanji,
    val proofUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

package com.example.janjisehat.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Menyimpan janji temu milik user yang sedang login di SharedPreferences (format JSON).
 * Setiap akun punya daftar janji temu sendiri berdasarkan email.
 */
class JanjiRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val session = SessionManager(context)

    private val storageKey: String
        get() = "janji_" + (session.currentEmail ?: "guest")

    fun getAll(): List<JanjiTemu> {
        val raw = prefs.getString(storageKey, null) ?: return emptyList()
        val array = JSONArray(raw)
        val result = mutableListOf<JanjiTemu>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                JanjiTemu(
                    code = obj.getString("code"),
                    dokterId = obj.getInt("dokterId"),
                    status = StatusJanji.valueOf(obj.getString("status")),
                    proofUri = if (obj.isNull("proofUri")) null else obj.getString("proofUri"),
                    createdAt = obj.optLong("createdAt", 0L)
                )
            )
        }
        return result.sortedByDescending { it.createdAt }
    }

    fun findByCode(code: String): JanjiTemu? = getAll().find { it.code == code }

    fun findByDokter(dokterId: Int): JanjiTemu? = getAll().find { it.dokterId == dokterId }

    /** Membuat janji temu baru. Layanan gratis (BPJS) langsung TERKONFIRMASI, berbayar menunggu pembayaran. */
    fun create(dokter: Dokter): JanjiTemu {
        val janji = JanjiTemu(
            code = nextCode(),
            dokterId = dokter.id,
            status = if (dokter.isFree) StatusJanji.TERKONFIRMASI else StatusJanji.MENUNGGU_PEMBAYARAN
        )
        save(getAll() + janji)
        return janji
    }

    fun updateStatus(code: String, status: StatusJanji, proofUri: String? = null) {
        val updated = getAll().map {
            if (it.code == code) it.copy(status = status, proofUri = proofUri ?: it.proofUri) else it
        }
        save(updated)
    }

    /** Simulasi konfirmasi klinik: semua janji yang menunggu konfirmasi menjadi TERKONFIRMASI. */
    fun confirmAllWaiting(): Int {
        val janjiList = getAll()
        val count = janjiList.count { it.status == StatusJanji.MENUNGGU_KONFIRMASI }
        save(janjiList.map {
            if (it.status == StatusJanji.MENUNGGU_KONFIRMASI) it.copy(status = StatusJanji.TERKONFIRMASI) else it
        })
        return count
    }

    /** Data contoh untuk akun demo agar halaman Janji Saya tidak kosong saat presentasi. */
    fun seedDemoJanji() {
        if (prefs.contains(storageKey)) return
        val now = System.currentTimeMillis()
        save(
            listOf(
                JanjiTemu(nextCode(), 1, StatusJanji.MENUNGGU_PEMBAYARAN, createdAt = now),
                JanjiTemu(nextCode(), 2, StatusJanji.TERKONFIRMASI, createdAt = now - 60_000),
                JanjiTemu(nextCode(), 3, StatusJanji.TERKONFIRMASI, createdAt = now - 120_000)
            )
        )
    }

    private fun save(janjiList: List<JanjiTemu>) {
        val array = JSONArray()
        janjiList.forEach { t ->
            array.put(
                JSONObject()
                    .put("code", t.code)
                    .put("dokterId", t.dokterId)
                    .put("status", t.status.name)
                    .put("proofUri", t.proofUri ?: JSONObject.NULL)
                    .put("createdAt", t.createdAt)
            )
        }
        prefs.edit { putString(storageKey, array.toString()) }
    }

    private fun nextCode(): String {
        val next = prefs.getInt(KEY_COUNTER, 216) + 1
        prefs.edit { putInt(KEY_COUNTER, next) }
        return String.format(Locale.US, "JS-2026-%05d", next)
    }

    companion object {
        private const val PREF_NAME = "janji_pref"
        private const val KEY_COUNTER = "janji_counter"
    }
}

package com.example.janjisehat.data

import com.example.janjisehat.data.api.RetrofitClient

/**
 * Sumber data jadwal praktik dokter.
 * Data utama diambil dari tabel mobile.dokter di Supabase; data lokal di bawah dipakai
 * sebagai cadangan (fallback) ketika aplikasi offline.
 */
object DokterRepository {

    const val SPESIALIS_SEMUA = "Semua"

    val categories = listOf(
        SPESIALIS_SEMUA,
        "Dokter Umum",
        "Dokter Anak",
        "Dokter Gigi",
        "Kandungan",
        "Penyakit Dalam"
    )

    enum class BiayaFilter(val label: String) {
        SEMUA("Semua biaya"),
        GRATIS("Gratis (BPJS)"),
        BERBAYAR("Berbayar")
    }

    // Data lokal = cadangan (fallback) saat offline
    private val localDokter = listOf(
        Dokter(
            id = 1,
            title = "dr. Rina Amelia, Sp.A",
            category = "Dokter Anak",
            hospital = "RS Awal Bros Pekanbaru",
            dayDate = "Senin, 14 Des 2026",
            shortDate = "14 Des 2026",
            time = "09:00 - 12:00 WIB",
            location = "RS Awal Bros Pekanbaru",
            locationNote = "Poli Anak, Gedung A Lt. 2",
            quota = 20,
            remaining = 8,
            price = 150000,
            description = "Dokter spesialis anak dengan pengalaman 10 tahun. Melayani konsultasi tumbuh kembang, imunisasi, gizi anak, serta keluhan demam, batuk, dan pilek pada bayi hingga remaja.",
            imageUrl = "https://ui-avatars.com/api/?name=Rina+Amelia&size=400&background=0E9F8E&color=ffffff&bold=true"
        ),
        Dokter(
            id = 2,
            title = "dr. Budi Santoso",
            category = "Dokter Umum",
            hospital = "Puskesmas Rumbai",
            dayDate = "Senin, 14 Des 2026",
            shortDate = "14 Des 2026",
            time = "08:00 - 12:00 WIB",
            location = "Puskesmas Rumbai Pekanbaru",
            locationNote = "Poli Umum, ruang pemeriksaan 1",
            quota = 40,
            remaining = 17,
            price = 0,
            description = "Dokter umum yang melayani pemeriksaan kesehatan dasar, keluhan ringan, surat keterangan sehat, dan rujukan ke dokter spesialis. Gratis untuk peserta BPJS Kesehatan.",
            imageUrl = "https://ui-avatars.com/api/?name=Budi+Santoso&size=400&background=0E9F8E&color=ffffff&bold=true"
        ),
        Dokter(
            id = 3,
            title = "drg. Sari Wulandari",
            category = "Dokter Gigi",
            hospital = "Klinik Gigi Senyum Sehat",
            dayDate = "Selasa, 15 Des 2026",
            shortDate = "15 Des 2026",
            time = "13:00 - 17:00 WIB",
            location = "Klinik Gigi Senyum Sehat Pekanbaru",
            locationNote = "Jl. Jend. Sudirman, Pekanbaru",
            quota = 12,
            remaining = 5,
            price = 100000,
            description = "Dokter gigi yang melayani pemeriksaan rutin, pembersihan karang gigi, penambalan, dan konsultasi perawatan gigi anak maupun dewasa.",
            imageUrl = "https://ui-avatars.com/api/?name=Sari+Wulandari&size=400&background=0E9F8E&color=ffffff&bold=true"
        ),
        Dokter(
            id = 4,
            title = "dr. Andi Pratama, Sp.PD",
            category = "Penyakit Dalam",
            hospital = "RSUD Arifin Achmad",
            dayDate = "Selasa, 15 Des 2026",
            shortDate = "15 Des 2026",
            time = "10:00 - 14:00 WIB",
            location = "RSUD Arifin Achmad Pekanbaru",
            locationNote = "Poli Penyakit Dalam, Gedung Rawat Jalan",
            quota = 25,
            remaining = 0,
            price = 0,
            description = "Spesialis penyakit dalam untuk konsultasi diabetes, hipertensi, gangguan lambung, dan kontrol penyakit kronis. Melayani pasien BPJS Kesehatan dengan rujukan.",
            imageUrl = "https://ui-avatars.com/api/?name=Andi+Pratama&size=400&background=0E9F8E&color=ffffff&bold=true"
        ),
        Dokter(
            id = 5,
            title = "dr. Maya Lestari, Sp.OG",
            category = "Kandungan",
            hospital = "Eka Hospital Pekanbaru",
            dayDate = "Rabu, 16 Des 2026",
            shortDate = "16 Des 2026",
            time = "09:00 - 13:00 WIB",
            location = "Eka Hospital Pekanbaru",
            locationNote = "Poli Kebidanan & Kandungan, Lt. 1",
            quota = 15,
            remaining = 6,
            price = 200000,
            description = "Dokter spesialis kebidanan dan kandungan. Melayani pemeriksaan kehamilan, USG, konsultasi program hamil, dan kesehatan reproduksi wanita.",
            imageUrl = "https://ui-avatars.com/api/?name=Maya+Lestari&size=400&background=0E9F8E&color=ffffff&bold=true"
        ),
        Dokter(
            id = 6,
            title = "dr. Hendra Gunawan",
            category = "Dokter Umum",
            hospital = "Klinik Pratama Sehat Bersama",
            dayDate = "Rabu, 16 Des 2026",
            shortDate = "16 Des 2026",
            time = "16:00 - 21:00 WIB",
            location = "Klinik Pratama Sehat Bersama Pekanbaru",
            locationNote = "Jl. Arifin Ahmad, Pekanbaru",
            quota = 30,
            remaining = 14,
            price = 50000,
            description = "Dokter umum praktik sore hingga malam, cocok untuk pekerja dan mahasiswa. Melayani pemeriksaan umum, cek tekanan darah, dan konsultasi kesehatan sehari-hari.",
            imageUrl = "https://ui-avatars.com/api/?name=Hendra+Gunawan&size=400&background=0E9F8E&color=ffffff&bold=true"
        ),
        Dokter(
            id = 7,
            title = "dr. Fitri Handayani, Sp.A",
            category = "Dokter Anak",
            hospital = "RS Santa Maria Pekanbaru",
            dayDate = "Kamis, 17 Des 2026",
            shortDate = "17 Des 2026",
            time = "14:00 - 17:00 WIB",
            location = "RS Santa Maria Pekanbaru",
            locationNote = "Poli Anak, Lt. 1",
            quota = 18,
            remaining = 9,
            price = 175000,
            description = "Spesialis anak dengan fokus pada alergi dan gangguan pernapasan anak. Melayani konsultasi asma, ruam kulit, serta imunisasi lengkap.",
            imageUrl = "https://ui-avatars.com/api/?name=Fitri+Handayani&size=400&background=0E9F8E&color=ffffff&bold=true"
        ),
        Dokter(
            id = 8,
            title = "dr. Rudi Hartono, Sp.PD",
            category = "Penyakit Dalam",
            hospital = "RS Awal Bros Pekanbaru",
            dayDate = "Jumat, 18 Des 2026",
            shortDate = "18 Des 2026",
            time = "08:00 - 11:00 WIB",
            location = "RS Awal Bros Pekanbaru",
            locationNote = "Poli Penyakit Dalam, Gedung B Lt. 3",
            quota = 20,
            remaining = 11,
            price = 250000,
            description = "Spesialis penyakit dalam untuk pemeriksaan fungsi ginjal, hati, dan kolesterol, serta medical check-up menyeluruh.",
            imageUrl = "https://ui-avatars.com/api/?name=Rudi+Hartono&size=400&background=0E9F8E&color=ffffff&bold=true"
        )
    )

    // Data yang sedang dipakai aplikasi: awalnya lokal, diganti data Supabase setelah sync berhasil
    @Volatile
    private var dokterList: List<Dokter> = localDokter

    /** true jika data yang tampil sudah berasal dari Supabase. */
    var isFromCloud = false
        private set

    /**
     * Ambil tabel mobile.dokter dari Supabase lalu ganti data lokal.
     * Return true jika berhasil; jika gagal (offline), data lokal tetap dipakai.
     */
    suspend fun syncFromSupabase(): Boolean = try {
        val remote = RetrofitClient.service.getDokter(RetrofitClient.API_KEY)
        if (remote.isNotEmpty()) {
            dokterList = remote.map { item ->
                val kuota = item.kuota ?: 20
                Dokter(
                    id = item.id.toInt(),
                    title = item.nama,
                    category = item.spesialis,
                    hospital = item.rumahSakit,
                    dayDate = item.tanggalPraktik,
                    shortDate = item.tanggalPraktik,
                    time = item.jamPraktik ?: "08:00 - 12:00 WIB",
                    location = item.lokasi,
                    locationNote = item.rumahSakit,
                    quota = kuota,
                    remaining = kuota / 2,
                    price = item.biaya.toInt(),
                    description = item.profil
                        ?: "${item.nama} melayani konsultasi ${item.spesialis.lowercase()} di ${item.rumahSakit}.",
                    imageUrl = "https://ui-avatars.com/api/?name=${item.nama.substringBefore(",").replace(" ", "+")}" +
                        "&size=400&background=0E9F8E&color=ffffff&bold=true",
                    latitude = item.latitude,
                    longitude = item.longitude
                )
            }
            isFromCloud = true
        }
        true
    } catch (e: Exception) {
        false
    }

    fun getAll(): List<Dokter> = dokterList

    /** Jadwal dokter terdekat untuk beranda. */
    fun getLatest(category: String = SPESIALIS_SEMUA): List<Dokter> =
        dokterList.filter { category == SPESIALIS_SEMUA || it.category == category }.take(5)

    fun getById(id: Int): Dokter? = dokterList.find { it.id == id }

    /** Cari dokter berdasarkan nama, lokasi, atau rumah sakit + filter spesialis & biaya. */
    fun search(
        query: String,
        category: String = SPESIALIS_SEMUA,
        priceFilter: BiayaFilter = BiayaFilter.SEMUA
    ): List<Dokter> {
        val keyword = query.trim().lowercase()
        return dokterList.filter { dokter ->
            val matchQuery = keyword.isEmpty() ||
                dokter.title.lowercase().contains(keyword) ||
                dokter.location.lowercase().contains(keyword) ||
                dokter.hospital.lowercase().contains(keyword) ||
                dokter.category.lowercase().contains(keyword)
            val matchCategory = category == SPESIALIS_SEMUA || dokter.category == category
            val matchPrice = when (priceFilter) {
                BiayaFilter.SEMUA -> true
                BiayaFilter.GRATIS -> dokter.isFree
                BiayaFilter.BERBAYAR -> !dokter.isFree
            }
            matchQuery && matchCategory && matchPrice
        }
    }
}

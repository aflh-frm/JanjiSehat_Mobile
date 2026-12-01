package com.example.eventpro_mobile.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Ganti dengan Project URL & Publishable Key dari dashboard Supabase milikmu
    const val BASE_URL = "https://jrvxfhgchiuthcsyzigo.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_Mn5cBOjKUjH-PrJZL4YjYQ_LF-Q9jCF"

    val service: NoteApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NoteApiService::class.java)
    }
}
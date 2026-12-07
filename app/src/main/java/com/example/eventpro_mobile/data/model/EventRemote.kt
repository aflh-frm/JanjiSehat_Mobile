package com.example.eventpro_mobile.data.model

import com.google.gson.annotations.SerializedName

data class EventRemote(
    val id: Long,
    val title: String,
    val category: String,
    val location: String,
    @SerializedName("event_date")
    val eventDate: String,
    val price: Long,
    val organizer: String,
    val latitude: Double? = null,   // kolom opsional di tabel mobile.event
    val longitude: Double? = null
)
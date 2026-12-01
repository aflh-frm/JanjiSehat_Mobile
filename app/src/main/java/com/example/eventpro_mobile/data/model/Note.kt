package com.example.eventpro_mobile.data.model

import com.google.gson.annotations.SerializedName

data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val category: String = "Umum",
    @SerializedName("is_pinned")
    val isPinned: Boolean = false,
    @SerializedName("create_at")
    val createAt: String? = null
)
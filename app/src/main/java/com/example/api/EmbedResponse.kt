package com.example.api

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class EmbedResponse(
    val id: String?,
    val embedUrl: String?,
    val html: String?
)

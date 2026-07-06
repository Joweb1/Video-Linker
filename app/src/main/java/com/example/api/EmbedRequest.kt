package com.example.api

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class EmbedRequest(
    val url: String,
    val platform: String
)

package com.example.shortlink.adapter.`in`.web.dto

/**
 * Request body for `POST /links`. [longUrl] is nullable so a missing or null
 * field reaches domain validation instead of failing JSON binding.
 */
data class CreateLinkRequest(
    val longUrl: String? = null,
)

/** Response body for a created link: [shortUrl] is absolute and based on the lab base URL. */
data class CreateLinkResponse(
    val shortCode: String,
    val shortUrl: String,
)

/** Unified error body: `{"error": "..."}`. */
data class ErrorResponse(
    val error: String,
)

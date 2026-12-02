package com.example.shortlink.domain

/**
 * A short link: the generated short code and the long URL it points to.
 * Pure data — no framework dependencies.
 */
data class Link(
    val shortCode: String,
    val longUrl: String,
)

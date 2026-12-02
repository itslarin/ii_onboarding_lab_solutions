package com.example.shortlink.application.port.`in`

/**
 * Incoming port: resolve a short code to its long URL.
 * Returns null when the code is unknown, malformed or in the wrong case.
 */
interface ResolveShortLinkUseCase {

    fun resolve(shortCode: String): String?
}

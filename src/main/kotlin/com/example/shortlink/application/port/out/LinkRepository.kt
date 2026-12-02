package com.example.shortlink.application.port.out

import com.example.shortlink.domain.Link

/**
 * Outgoing port: persistence of short links.
 * Implemented by an adapter (in-memory in this lab).
 */
interface LinkRepository {

    fun save(link: Link)

    /** Case-sensitive lookup by exact short code; returns null when absent. */
    fun findByShortCode(shortCode: String): Link?

    fun existsByShortCode(shortCode: String): Boolean
}

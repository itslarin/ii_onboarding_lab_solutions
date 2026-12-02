package com.example.shortlink.application.port.`in`

import com.example.shortlink.domain.Link

/**
 * Incoming port: create a short link.
 * Throws [com.example.shortlink.domain.InvalidLongUrl] when the input is invalid.
 */
interface CreateShortLinkUseCase {

    fun create(longUrl: String?): Link
}

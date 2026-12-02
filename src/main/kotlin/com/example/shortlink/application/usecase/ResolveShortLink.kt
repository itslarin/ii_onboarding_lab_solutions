package com.example.shortlink.application.usecase

import com.example.shortlink.application.port.`in`.ResolveShortLinkUseCase
import com.example.shortlink.application.port.out.LinkRepository
import com.example.shortlink.domain.ShortCodeGenerator
import org.springframework.stereotype.Service

/**
 * Resolves a short code to its long URL.
 *
 * Lookup is case-sensitive; malformed codes (outside Base62 or wrong length)
 * are rejected up front and resolve to null rather than reaching the store.
 */
@Service
class ResolveShortLink(
    private val repository: LinkRepository,
) : ResolveShortLinkUseCase {

    override fun resolve(shortCode: String): String? {
        if (!ShortCodeGenerator.isValidCode(shortCode)) return null
        return repository.findByShortCode(shortCode)?.longUrl
    }
}

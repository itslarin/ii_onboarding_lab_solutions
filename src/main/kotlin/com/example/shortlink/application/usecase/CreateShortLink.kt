package com.example.shortlink.application.usecase

import com.example.shortlink.application.port.`in`.CreateShortLinkUseCase
import com.example.shortlink.application.port.out.LinkRepository
import com.example.shortlink.domain.InvalidLongUrl
import com.example.shortlink.domain.Link
import com.example.shortlink.domain.ShortCodeExhaustedException
import com.example.shortlink.domain.ShortCodeGenerator
import com.example.shortlink.domain.UrlValidator
import org.springframework.stereotype.Service

/**
 * Creates a short link: validate the long URL, generate a unique short code,
 * store the link.
 *
 * There is deliberately no deduplication: every call produces a new code for
 * the same [longUrl]. Collisions are retried up to [MAX_ATTEMPTS] times, then
 * [ShortCodeExhaustedException] is raised.
 */
@Service
class CreateShortLink(
    private val repository: LinkRepository,
    private val generator: ShortCodeGenerator,
) : CreateShortLinkUseCase {

    override fun create(longUrl: String?): Link {
        val validUrl = UrlValidator.validate(longUrl)
        val shortCode = generateUniqueCode()
        val link = Link(shortCode = shortCode, longUrl = validUrl)
        repository.save(link)
        return link
    }

    private fun generateUniqueCode(): String {
        repeat(MAX_ATTEMPTS) {
            val candidate = generator.generate()
            if (!repository.existsByShortCode(candidate)) return candidate
        }
        throw ShortCodeExhaustedException()
    }

    companion object {
        /** Initial attempt plus up to three retries on collision, per the lab contract. */
        const val MAX_ATTEMPTS = 4
    }
}

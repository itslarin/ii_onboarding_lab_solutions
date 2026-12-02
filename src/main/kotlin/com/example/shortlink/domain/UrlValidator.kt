package com.example.shortlink.domain

/**
 * Business rule violation for an invalid long URL input.
 * Each concrete error carries the message the API must return for it.
 */
sealed class InvalidLongUrl(message: String) : RuntimeException(message) {
    class Required : InvalidLongUrl("longUrl is required")
    class UnsupportedScheme : InvalidLongUrl("longUrl must start with http:// or https://")
    class TooLong : InvalidLongUrl("longUrl must be at most 2048 characters")
}

/**
 * Business-level failure: a usable short code could not be generated after all
 * retry attempts. Maps to a server error, not a client error.
 */
class ShortCodeExhaustedException :
    RuntimeException("could not allocate a unique short code")

/**
 * Validates a long URL against the short link service rules:
 * not null, not blank, at most 2048 characters and starting with
 * [http://] or [https://]. These rules are business rules and live in the
 * domain, not in the web layer.
 */
object UrlValidator {

    const val MAX_LENGTH = 2048

    private val ALLOWED_PREFIXES = listOf("http://", "https://")

    /**
     * Validates [longUrl] and returns the original value on success.
     * Blank (empty / whitespace-only / null) input maps to [InvalidLongUrl.Required].
     */
    fun validate(longUrl: String?): String {
        if (longUrl.isNullOrBlank()) throw InvalidLongUrl.Required()
        if (longUrl.length > MAX_LENGTH) throw InvalidLongUrl.TooLong()
        if (ALLOWED_PREFIXES.none { longUrl.startsWith(it) }) throw InvalidLongUrl.UnsupportedScheme()
        return longUrl
    }
}

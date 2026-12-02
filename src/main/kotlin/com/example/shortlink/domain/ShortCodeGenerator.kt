package com.example.shortlink.domain

import java.security.SecureRandom

/**
 * Generates random short codes: exactly [CODE_LENGTH] characters from
 * [ALPHABET] (Base62: `[0-9a-zA-Z]`).
 *
 * This is domain logic: shortening is the service's core responsibility, so the
 * code format and alphabet belong to the business rules, not to an adapter.
 *
 * An injectable [random] keeps the generator testable without a port.
 * The class is `open` so tests can substitute deterministic codes.
 */
open class ShortCodeGenerator(
    private val random: SecureRandom = SecureRandom(),
) {

    open fun generate(): String {
        val chars = CharArray(CODE_LENGTH) { ALPHABET[nextIndex()] }
        return String(chars)
    }

    /**
     * Rejection sampling: values >= [REJECTION_LIMIT] are redrawn so every
     * alphabet symbol stays equally likely (256 is not a multiple of 62).
     */
    private fun nextIndex(): Int {
        var value: Int
        do {
            value = random.nextInt(BYTE_RANGE)
        } while (value >= REJECTION_LIMIT)
        return value % ALPHABET.length
    }

    companion object {
        const val CODE_LENGTH = 6
        const val ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"

        private const val BYTE_RANGE = 256
        private const val REJECTION_LIMIT = BYTE_RANGE - (BYTE_RANGE % ALPHABET.length)

        private val VALID_CODE = Regex("^[0-9a-zA-Z]{$CODE_LENGTH}$")

        /** Whether [code] is a well-formed short code: exactly 6 Base62 characters. */
        fun isValidCode(code: String): Boolean = VALID_CODE.matches(code)
    }
}

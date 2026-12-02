package com.example.shortlink.domain

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

@Tag("lab01")
class ShortCodeGeneratorTest {

    private val generator = ShortCodeGenerator()
    private val base62 = Regex("^[0-9a-zA-Z]{6}$")

    @Test
    @DisplayName("every generated code is 6 Base62 characters")
    fun should_generate_base62_codes_when_large_sample_is_drawn() {
        val codes = List(10_000) { generator.generate() }

        assertThat(codes).allMatch { base62.matches(it) }
    }

    @Test
    @DisplayName("generated codes are not all identical (the generator is random)")
    fun should_produce_varied_codes_when_generation_repeats() {
        val codes = List(100) { generator.generate() }

        assertThat(codes.toSet()).hasSizeGreaterThan(1)
    }

    @Test
    @DisplayName("the alphabet covers all 62 Base62 symbols")
    fun should_expose_full_base62_alphabet() {
        assertThat(ShortCodeGenerator.ALPHABET).hasSize(62)
        assertThat(ShortCodeGenerator.ALPHABET.toSet()).hasSize(62)
    }

    @Test
    @DisplayName("valid codes are recognized")
    fun should_accept_base62_codes_when_validating() {
        listOf("aB3xY9", "000000", "ZZZZZZ", "abcDEF").forEach {
            assertThat(ShortCodeGenerator.isValidCode(it)).describedAs(it).isTrue()
        }
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "aB3xY-",  // hyphen outside Base62
            "aB3xY_",  // underscore outside Base62
            "aB3xY ",  // trailing space
            "aB3xY9a", // too long
            "aB3xY",   // too short
            "",
            "äB3xY9",  // non-ASCII letter
        ],
    )
    @DisplayName("non-Base62 or wrong-length codes are rejected")
    fun should_reject_invalid_codes_when_validating(code: String) {
        assertThat(ShortCodeGenerator.isValidCode(code)).describedAs(code).isFalse()
    }
}

package com.example.shortlink.domain

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.NullSource
import org.junit.jupiter.params.provider.ValueSource

@Tag("lab01")
class UrlValidatorTest {

    @Test
    @DisplayName("valid http URLs are accepted unchanged")
    fun should_return_original_url_when_url_is_valid() {
        val url = "https://example.com/some/path?x=1&y=2"
        assertThat(UrlValidator.validate(url)).isEqualTo(url)
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("null longUrl is rejected as required")
    fun should_throw_required_when_url_is_null(url: String?) {
        assertThatThrownBy { UrlValidator.validate(url) }
            .isInstanceOf(InvalidLongUrl.Required::class.java)
            .hasMessage("longUrl is required")
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   ", "\t\n"])
    @DisplayName("blank longUrl is rejected as required")
    fun should_throw_required_when_url_is_blank(url: String) {
        assertThatThrownBy { UrlValidator.validate(url) }
            .isInstanceOf(InvalidLongUrl.Required::class.java)
            .hasMessage("longUrl is required")
    }

    @ParameterizedTest
    @ValueSource(strings = ["ftp://example.com", "example.com", "httpx://example.com", "//example.com"])
    @DisplayName("URLs without http:// or https:// are rejected")
    fun should_throw_unsupported_scheme_when_url_has_wrong_scheme(url: String) {
        assertThatThrownBy { UrlValidator.validate(url) }
            .isInstanceOf(InvalidLongUrl.UnsupportedScheme::class.java)
            .hasMessage("longUrl must start with http:// or https://")
    }

    @Test
    @DisplayName("2048 characters is the accepted maximum")
    fun should_accept_url_when_length_is_exactly_2048() {
        val prefix = "https://example.com/"
        val url = prefix + "a".repeat(UrlValidator.MAX_LENGTH - prefix.length)
        assertThat(url).hasSize(2048)
        assertThat(UrlValidator.validate(url)).isEqualTo(url)
    }

    @Test
    @DisplayName("2049 characters is rejected")
    fun should_throw_too_long_when_url_exceeds_2048() {
        val prefix = "https://example.com/"
        val url = prefix + "a".repeat(UrlValidator.MAX_LENGTH - prefix.length + 1)
        assertThatThrownBy { UrlValidator.validate(url) }
            .isInstanceOf(InvalidLongUrl.TooLong::class.java)
            .hasMessage("longUrl must be at most 2048 characters")
    }
}

package com.example.shortlink.domain

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

@Tag("lab01")
class LinkTest {

    @Test
    @DisplayName("Link carries shortCode and longUrl and compares by value")
    fun should_compare_by_value_when_fields_are_equal() {
        val first = Link("aB3xY9", "https://example.com")
        val second = Link("aB3xY9", "https://example.com")

        assertThat(first).isEqualTo(second)
        assertThat(first.shortCode).isEqualTo("aB3xY9")
        assertThat(first.longUrl).isEqualTo("https://example.com")
    }
}

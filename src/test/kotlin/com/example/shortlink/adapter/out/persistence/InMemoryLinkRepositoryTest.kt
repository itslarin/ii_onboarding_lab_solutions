package com.example.shortlink.adapter.out.persistence

import com.example.shortlink.domain.Link
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

@Tag("lab01")
class InMemoryLinkRepositoryTest {

    private val repository = InMemoryLinkRepository()

    @Test
    @DisplayName("a saved link is found by its exact code")
    fun should_find_saved_link_when_code_is_exact() {
        val link = Link("aB3xY9", "https://example.com")
        repository.save(link)

        assertThat(repository.findByShortCode("aB3xY9")).isEqualTo(link)
        assertThat(repository.existsByShortCode("aB3xY9")).isTrue()
    }

    @Test
    @DisplayName("lookup is case-sensitive")
    fun should_not_find_link_when_case_differs() {
        repository.save(Link("aB3xY9", "https://example.com"))

        assertThat(repository.findByShortCode("ab3xy9")).isNull()
        assertThat(repository.existsByShortCode("ab3xy9")).isFalse()
    }

    @Test
    @DisplayName("an unknown code is not found")
    fun should_return_null_when_code_was_never_saved() {
        assertThat(repository.findByShortCode("zzZZzz")).isNull()
        assertThat(repository.existsByShortCode("zzZZzz")).isFalse()
    }

    @Test
    @DisplayName("saving the same code again overwrites the stored link")
    fun should_overwrite_when_same_code_is_saved_again() {
        repository.save(Link("aB3xY9", "https://example.com/old"))
        val replacement = Link("aB3xY9", "https://example.com/new")
        repository.save(replacement)

        assertThat(repository.findByShortCode("aB3xY9")).isEqualTo(replacement)
    }
}

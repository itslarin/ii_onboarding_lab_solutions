package com.example.shortlink.application.usecase

import com.example.shortlink.application.port.out.LinkRepository
import com.example.shortlink.domain.Link
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

@Tag("lab01")
class ResolveShortLinkTest {

    @Test
    @DisplayName("an exact stored code resolves to its long URL")
    fun should_resolve_long_url_when_code_exists() {
        val repository = MapLinkRepository(mapOf("aB3xY9" to "https://example.com/target"))
        val useCase = ResolveShortLink(repository)

        assertThat(useCase.resolve("aB3xY9")).isEqualTo("https://example.com/target")
    }

    @Test
    @DisplayName("lookup is case-sensitive: wrong case does not resolve")
    fun should_return_null_when_code_differs_in_case() {
        val repository = MapLinkRepository(mapOf("aB3xY9" to "https://example.com/target"))
        val useCase = ResolveShortLink(repository)

        assertThat(useCase.resolve("ab3xy9")).isNull()
    }

    @Test
    @DisplayName("codes outside Base62 never resolve")
    fun should_return_null_when_code_is_not_base62() {
        val repository = MapLinkRepository(mapOf("aB3xY-" to "https://example.com/target"))
        val useCase = ResolveShortLink(repository)

        assertThat(useCase.resolve("aB3xY-")).isNull()
    }

    @Test
    @DisplayName("an unknown but well-formed code returns null")
    fun should_return_null_when_code_is_unknown() {
        val useCase = ResolveShortLink(MapLinkRepository(emptyMap()))

        assertThat(useCase.resolve("zzZZzz")).isNull()
    }

    private class MapLinkRepository(private val links: Map<String, String>) : LinkRepository {
        override fun save(link: Link) = Unit

        override fun findByShortCode(shortCode: String): Link? =
            links[shortCode]?.let { Link(shortCode, it) }

        override fun existsByShortCode(shortCode: String): Boolean = shortCode in links
    }
}

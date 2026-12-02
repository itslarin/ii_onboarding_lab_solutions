package com.example.shortlink.application.usecase

import com.example.shortlink.application.port.out.LinkRepository
import com.example.shortlink.domain.InvalidLongUrl
import com.example.shortlink.domain.Link
import com.example.shortlink.domain.ShortCodeExhaustedException
import com.example.shortlink.domain.ShortCodeGenerator
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

@Tag("lab01")
class CreateShortLinkTest {

    private val generator = ShortCodeGenerator()

    @Test
    @DisplayName("a valid URL is stored with a fresh valid short code")
    fun should_store_link_when_url_is_valid() {
        val repository = StubLinkRepository()
        val useCase = CreateShortLink(repository, generator)

        val link = useCase.create("https://example.com")

        assertThat(link.longUrl).isEqualTo("https://example.com")
        assertThat(link.shortCode).matches("^[0-9a-zA-Z]{6}$")
        assertThat(repository.saved).containsExactly(link)
    }

    @Test
    @DisplayName("no deduplication: the same URL produces distinct codes")
    fun should_issue_new_code_when_same_url_is_submitted_twice() {
        val useCase = CreateShortLink(StubLinkRepository(), generator)

        val first = useCase.create("https://example.com/dup")
        val second = useCase.create("https://example.com/dup")

        assertThat(first.shortCode).isNotEqualTo(second.shortCode)
        assertThat(second.longUrl).isEqualTo("https://example.com/dup")
    }

    @Test
    @DisplayName("invalid URLs are rejected before a code is generated")
    fun should_throw_invalid_url_when_input_is_blank() {
        val repository = StubLinkRepository()
        val useCase = CreateShortLink(repository, generator)

        assertThatThrownBy { useCase.create("   ") }
            .isInstanceOf(InvalidLongUrl.Required::class.java)
        assertThat(repository.saved).isEmpty()
    }

    @Test
    @DisplayName("a collision triggers regeneration until a free code is found")
    fun should_retry_when_first_generated_code_collides() {
        val repository = StubLinkRepository(existing = mutableSetOf("collid"))
        val scripted = ScriptedGenerator("collid", "free01")
        val useCase = CreateShortLink(repository, scripted)

        val link = useCase.create("https://example.com")

        assertThat(link.shortCode).isEqualTo("free01")
        assertThat(scripted.calls).isEqualTo(2)
    }

    @Test
    @DisplayName("persistent collisions exhaust the retries and raise a server-level failure")
    fun should_throw_exhausted_when_every_attempt_collides() {
        val repository = StubLinkRepository(existing = mutableSetOf("collid"))
        val scripted = ScriptedGenerator("collid", "collid", "collid", "collid", "collid")
        val useCase = CreateShortLink(repository, scripted)

        assertThatThrownBy { useCase.create("https://example.com") }
            .isInstanceOf(ShortCodeExhaustedException::class.java)
        assertThat(scripted.calls).isEqualTo(CreateShortLink.MAX_ATTEMPTS)
        assertThat(repository.saved).isEmpty()
    }

    /** Repository stub backed by a set of taken codes. */
    private class StubLinkRepository(existing: MutableSet<String> = mutableSetOf()) : LinkRepository {
        private val taken = existing
        val saved = mutableListOf<Link>()

        override fun save(link: Link) {
            taken += link.shortCode
            saved += link
        }

        override fun findByShortCode(shortCode: String): Link? = null

        override fun existsByShortCode(shortCode: String): Boolean = shortCode in taken
    }

    /** Generator stub that yields preset codes in order and counts calls. */
    private class ScriptedGenerator(vararg private val codes: String) : ShortCodeGenerator() {
        var calls = 0
            private set

        override fun generate(): String = codes[calls++]
    }
}

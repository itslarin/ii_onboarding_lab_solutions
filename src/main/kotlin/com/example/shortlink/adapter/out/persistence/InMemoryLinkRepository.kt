package com.example.shortlink.adapter.out.persistence

import com.example.shortlink.application.port.out.LinkRepository
import com.example.shortlink.domain.Link
import org.springframework.stereotype.Repository
import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory [LinkRepository]: links live for the lifetime of the process and are
 * lost on restart. Keys are short codes, looked up case-sensitively.
 */
@Repository
class InMemoryLinkRepository : LinkRepository {

    private val links = ConcurrentHashMap<String, Link>()

    override fun save(link: Link) {
        links[link.shortCode] = link
    }

    override fun findByShortCode(shortCode: String): Link? = links[shortCode]

    override fun existsByShortCode(shortCode: String): Boolean = links.containsKey(shortCode)
}

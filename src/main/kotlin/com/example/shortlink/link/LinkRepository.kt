package com.example.shortlink.link

import java.util.concurrent.ConcurrentHashMap
import org.springframework.stereotype.Repository

/**
 * In-memory хранилище коротких ссылок.
 * Два индекса одной сущности Link:
 *  - byCode: shortCode -> Link (lookup для редиректа)
 *  - byUrl:  longUrl   -> Link (дедупликация)
 * Живёт в памяти процесса, при рестарте очищается.
 */
@Repository
class LinkRepository {

    private val byCode = ConcurrentHashMap<String, Link>()
    private val byUrl = ConcurrentHashMap<String, Link>()

    fun save(link: Link): Link {
        byCode[link.shortCode] = link
        return link
    }

    fun findByCode(shortCode: String): Link? = byCode[shortCode]

    /**
     * Атомарный get-or-create: если longUrl уже сокращался, возвращает
     * Existing(link); иначе создаёт через factory и возвращает Created(link).
     * Флаг формируется внутри лямбды computeIfAbsent, поэтому Created/Existing
     * определяется атомарно с созданием — гонок между потоками нет.
     *
     * Инвариант согласованности byUrl/byCode: запись в оба индекса
     * происходит ТОЛЬКО внутри лямбды computeIfAbsent ниже — это
     * единственная точка записи, не вводите других путей записи.
     */
    fun getOrCreate(longUrl: String, factory: (String) -> Link): CreateResult {
        var created: CreateResult.Created? = null
        val link = byUrl.computeIfAbsent(longUrl) { url ->
            val newLink = factory(url)
            byCode[newLink.shortCode] = newLink
            created = CreateResult.Created(newLink)
            newLink
        }
        return created ?: CreateResult.Existing(link)
    }
}

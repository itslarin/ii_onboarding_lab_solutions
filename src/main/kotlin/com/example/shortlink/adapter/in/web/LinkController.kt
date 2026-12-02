package com.example.shortlink.adapter.`in`.web

import com.example.shortlink.adapter.`in`.web.dto.CreateLinkRequest
import com.example.shortlink.adapter.`in`.web.dto.CreateLinkResponse
import com.example.shortlink.adapter.`in`.web.dto.ErrorResponse
import com.example.shortlink.application.port.`in`.CreateShortLinkUseCase
import com.example.shortlink.application.port.`in`.ResolveShortLinkUseCase
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.net.URI

/**
 * HTTP adapter for short links. Contains no business logic: it delegates to the
 * incoming ports and translates results into HTTP responses.
 */
@RestController
class LinkController(
    private val createShortLink: CreateShortLinkUseCase,
    private val resolveShortLink: ResolveShortLinkUseCase,
) {

    @PostMapping("/links")
    fun create(@RequestBody request: CreateLinkRequest): ResponseEntity<CreateLinkResponse> {
        val link = createShortLink.create(request.longUrl)
        val response = CreateLinkResponse(
            shortCode = link.shortCode,
            shortUrl = "$BASE_URL/${link.shortCode}",
        )
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .location(URI.create("/${link.shortCode}"))
            .body(response)
    }

    @GetMapping("/{code}")
    fun resolve(@PathVariable code: String): ResponseEntity<*> {
        val longUrl = resolveShortLink.resolve(code)
            ?: return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse("short code not found"))
        return ResponseEntity
            .status(HttpStatus.FOUND)
            .location(URI.create(longUrl))
            .build<Void>()
    }

    companion object {
        /** Hardcoded for lab 01; moved to configuration in a later lab. */
        const val BASE_URL = "http://localhost:8080"
    }
}

package com.example.shortlink.adapter.`in`.web

import com.example.shortlink.adapter.`in`.web.dto.ErrorResponse
import com.example.shortlink.domain.InvalidLongUrl
import com.example.shortlink.domain.ShortCodeExhaustedException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/**
 * Translates exceptions into the unified `{"error": "..."}` body, including
 * framework-level failures such as malformed JSON and unsupported media types.
 */
@RestControllerAdvice
class RestExceptionHandler {

    private val log = LoggerFactory.getLogger(RestExceptionHandler::class.java)

    @ExceptionHandler(InvalidLongUrl::class)
    fun handleInvalidLongUrl(exception: InvalidLongUrl): ResponseEntity<ErrorResponse> =
        error(HttpStatus.BAD_REQUEST, exception.message!!)

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleMalformedBody(exception: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> =
        error(HttpStatus.BAD_REQUEST, "malformed request body")

    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    fun handleUnsupportedMediaType(exception: HttpMediaTypeNotSupportedException): ResponseEntity<ErrorResponse> =
        error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "unsupported media type")

    @ExceptionHandler(ShortCodeExhaustedException::class)
    fun handleCodeExhausted(exception: ShortCodeExhaustedException): ResponseEntity<ErrorResponse> {
        log.error("Failed to allocate a unique short code", exception)
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "internal server error")
    }

    private fun error(status: HttpStatus, message: String) =
        ResponseEntity.status(status).body(ErrorResponse(message))
}

package com.example.shortlink.link

/**
 * Результат сокращения URL — два исхода контракта POST /links:
 *  - Created: longUrl новый, ссылка создана -> HTTP 201
 *  - Existing: longUrl уже сокращался, возвращена существующая ссылка -> HTTP 200
 */
sealed interface CreateResult {
    data class Created(val link: Link) : CreateResult
    data class Existing(val link: Link) : CreateResult
}

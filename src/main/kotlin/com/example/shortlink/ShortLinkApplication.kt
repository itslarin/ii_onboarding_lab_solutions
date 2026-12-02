package com.example.shortlink

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class ShortLinkApplication

fun main(args: Array<String>) {
    runApplication<ShortLinkApplication>(*args)
}

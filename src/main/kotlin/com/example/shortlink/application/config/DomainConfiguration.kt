package com.example.shortlink.application.config

import com.example.shortlink.domain.ShortCodeGenerator
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Wires domain collaborators that are not Spring components themselves
 * (the domain stays framework-free).
 */
@Configuration
class DomainConfiguration {

    @Bean
    fun shortCodeGenerator(): ShortCodeGenerator = ShortCodeGenerator()
}

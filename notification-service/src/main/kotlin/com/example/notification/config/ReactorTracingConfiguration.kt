package com.example.notification.config

import io.micrometer.context.ContextRegistry
import io.micrometer.observation.ObservationRegistry
import io.micrometer.tracing.Tracer
import io.micrometer.tracing.contextpropagation.ObservationAwareSpanThreadLocalAccessor
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ReactorTracingConfiguration {

    @Bean
    fun spanThreadLocalAccessor(
        observationRegistry: ObservationRegistry,
        tracer: Tracer
    ) = ObservationAwareSpanThreadLocalAccessor(
        observationRegistry,
        tracer
    ).also {
        ContextRegistry.getInstance()
            .registerThreadLocalAccessor(it)
    }
}
package com.example.notification.component

import com.example.notification.dto.OutboxEventDto
import io.micrometer.tracing.Span
import io.micrometer.tracing.Tracer
import org.springframework.stereotype.Component

@Component
class TraceContextBinder(
    private val tracer: Tracer
) {

    fun start(event: OutboxEventDto): Span {
        val builder = tracer.spanBuilder()
            .name("notification-received")

        val traceId = event.traceId
        val spanId = event.spanId

        if (isValidContext(traceId, spanId)) {
            val parent = tracer.traceContextBuilder()
                .traceId(traceId!!)
                .spanId(spanId!!)
                .sampled(event.sampled.toSampled())
                .build()

            builder.setParent(parent)
        } else {
            builder.setNoParent()
        }

        return builder.start().apply {
            tag("event.id", event.id)
            tag("event.type", event.eventType ?: "unknown")
        }
    }

    private fun isValidContext(
        traceId: String?,
        spanId: String?
    ): Boolean {
        val validTraceId = traceId?.matches(
            Regex("^(?:[0-9a-fA-F]{16}|[0-9a-fA-F]{32})$")
        ) == true

        val validSpanId = spanId?.matches(
            Regex("^[0-9a-fA-F]{16}$")
        ) == true

        return validTraceId && validSpanId
    }

    private fun String?.toSampled(): Boolean? =
        when (this?.lowercase()) {
            "1", "true" -> true
            "0", "false" -> false
            else -> null
        }
}
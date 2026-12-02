package com.example.notification.service

import com.example.notification.component.TraceContextBinder
import com.example.notification.mapper.MappedTicketEvent
import com.example.notification.mapper.TicketEventMapper
import io.micrometer.tracing.contextpropagation.ObservationAwareSpanThreadLocalAccessor
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.reactor.ReactorContext
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import reactor.util.context.Context

@Component
class TicketNotificationConsumer(
    private val eventMapper: TicketEventMapper,
    private val idempotencyService: IdempotencyService,
    private val notificationService: TicketNotificationService,
    private val traceContextBinder: TraceContextBinder
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = ["outbox.event.Ticket"],
        groupId = "\${spring.kafka.consumer.group-id}"
    )
    suspend fun consume(message: String) {
        val mapped = eventMapper.map(message)
        val span = traceContextBinder.start(mapped.event)
        val reactorContext = ReactorContext(
            Context.of(ObservationAwareSpanThreadLocalAccessor.KEY, span)
        )

        try {
            withContext(reactorContext) { handle(mapped) }
        } catch (e: Throwable) {
            span.error(e)
            throw e
        } finally {
            span.end()
        }
    }

    private suspend fun handle(mapped: MappedTicketEvent) {
        val eventId = mapped.event.id

        if (!idempotencyService.tryClaim(eventId)) {
            log.info("Duplicate event skipped: {}", eventId)
            return
        }

        try {
            notificationService.send(mapped.ticket)
        } catch (e: Throwable) {
            releaseQuietly(eventId)
            throw e
        }

        log.info("Ticket notification completed: {}", eventId)
    }

    private suspend fun releaseQuietly(eventId: String) {
        withContext(NonCancellable) {
            try {
                idempotencyService.release(eventId)
            } catch (e: Exception) {
                log.error("Failed to release event: {}", eventId, e)
            }
        }
    }
}
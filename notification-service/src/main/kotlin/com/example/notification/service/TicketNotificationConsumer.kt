package com.example.notification.service

import com.example.notification.component.TraceContextBinder
import com.example.notification.exception.EventAlreadyProcessedException
import com.example.notification.mapper.MappedTicketEvent
import com.example.notification.mapper.TicketEventMapper
import io.micrometer.tracing.contextpropagation.ObservationAwareSpanThreadLocalAccessor
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono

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
    fun consume(message: String): Mono<Void> =
        Mono.fromCallable { eventMapper.map(message) }
            .flatMap { process(it) }

    private fun process(event: MappedTicketEvent): Mono<Void> {
        val span = traceContextBinder.start(event.event)

        return idempotencyService.claim(event.event.id)
            .then(
                Mono.defer {
                    notificationService.send(event.ticket)
                }.doOnSuccess {
                    log.info(
                        "Ticket notification completed: {}",
                        event.event.id
                    )
                }.onErrorResume { error ->
                    releaseAndPropagate(event.event.id, error)
                }
            )
            .onErrorResume(EventAlreadyProcessedException::class.java) {
                log.info("Duplicate event skipped: {}", event.event.id)
                Mono.empty<Void>()
            }
            .doOnError(span::error)
            .doFinally { span.end() }
            .contextWrite {
                it.put(ObservationAwareSpanThreadLocalAccessor.KEY, span)
            }
    }

    private fun releaseAndPropagate(
        eventId: String,
        error: Throwable
    ): Mono<Void> =
        idempotencyService.release(eventId)
            .onErrorResume { cleanupError ->
                log.error("Failed to release event: {}", eventId, cleanupError)
                Mono.empty<Void>()
            }
            .then(Mono.error<Void>(error))
}
package com.example.notification.service

import com.example.notification.model.ProcessedEvent
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import tools.jackson.databind.ObjectMapper
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@SpringBootTest(
    properties = [
        "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false",
        "management.tracing.sampling.probability=0.0"
    ]
)
class TicketNotificationConsumerTest {

    @Autowired
    private lateinit var consumer: TicketNotificationConsumer

    @Autowired
    private lateinit var idempotencyService: IdempotencyService

    @Autowired
    private lateinit var mongoTemplate: ReactiveMongoTemplate

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `should process ticket event only once`() = runBlocking {
        val eventId = UUID.randomUUID().toString()
        val ticketId = UUID.randomUUID().toString()

        val ticketPayload = objectMapper.writeValueAsString(
            mapOf(
                "id" to ticketId,
                "description" to "CI test ticket",
                "notes" to "Idempotency test",
                "assignee" to "test-user",
                "ticketDate" to "2026-12-02T10:00:00",
                "priorityType" to "HIGH",
                "ticketStatus" to "OPEN",
                "createdAt" to "2026-12-02T10:00:00",
                "updatedAt" to "2026-12-02T10:00:00"
            )
        )

        val message = objectMapper.writeValueAsString(
            mapOf(
                "id" to eventId,
                "aggregate_type" to "Ticket",
                "aggregate_id" to ticketId,
                "event_type" to "TicketCreated",
                "payload" to ticketPayload,
                "trace_id" to "6b104d10fdb2dfa8841dcf296a23017a",
                "span_id" to "3fa775b6037d9847",
                "sampled" to "0",
                "db_committed_at" to "2026-12-02T10:00:00Z"
            )
        )

        try {
            // First delivery
            consumer.consume(message)

            val firstRecord = requireNotNull(
                mongoTemplate.findById(
                    eventId,
                    ProcessedEvent::class.java
                ).awaitSingleOrNull()
            )

            assertEquals(eventId, firstRecord.id)

            // Same event delivered again
            consumer.consume(message)

            val secondRecord = requireNotNull(
                mongoTemplate.findById(
                    eventId,
                    ProcessedEvent::class.java
                ).awaitSingleOrNull()
            )

            assertEquals(
                firstRecord.processedAt,
                secondRecord.processedAt
            )
        } finally {
            idempotencyService.release(eventId)
        }
    }

    @Test
    fun `should reject duplicate event claim`() = runBlocking {
        val eventId = UUID.randomUUID().toString()

        try {
            assertTrue(idempotencyService.tryClaim(eventId))
            assertFalse(idempotencyService.tryClaim(eventId))
        } finally {
            idempotencyService.release(eventId)
        }
    }
}

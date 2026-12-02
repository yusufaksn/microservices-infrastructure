package com.example.notification.mapper

import com.example.notification.dto.OutboxEventDto
import com.example.notification.dto.TicketDto
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

data class MappedTicketEvent(
    val event: OutboxEventDto,
    val ticket: TicketDto
)

@Component
class TicketEventMapper(
    private val objectMapper: ObjectMapper
) {

    fun map(message: String): MappedTicketEvent {
        val event = objectMapper.readValue(
            message,
            OutboxEventDto::class.java
        )

        require(event.id.isNotBlank()) {
            "Outbox event ID is missing"
        }

        val payload = objectMapper.readTree(event.payload)

        val ticket = objectMapper.treeToValue(
            payload,
            TicketDto::class.java
        )

        require(!ticket.id.isNullOrBlank()) {
            "Ticket ID is missing: ${event.id}"
        }

        return MappedTicketEvent(event, ticket)
    }
}
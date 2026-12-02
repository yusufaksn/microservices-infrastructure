package com.example.notification.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class TicketKafkaEvent(
    val payload: Payload? = null
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    data class Payload(
        val before: TicketDto? = null,
        val after: TicketDto? = null,
        val op: String? = null
    )
}
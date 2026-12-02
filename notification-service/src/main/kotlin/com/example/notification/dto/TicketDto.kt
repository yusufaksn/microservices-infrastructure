package com.example.notification.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class TicketDto(
    val id: String? = null,
    val description: String? = null,
    val notes: String? = null,
    val assignee: String? = null,
    val ticketDate: String? = null,
    val priorityType: String? = null,
    val ticketStatus: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)
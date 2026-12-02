package com.example.notification.service

import com.example.notification.dto.TicketDto
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class TicketNotificationService {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun send(ticket: TicketDto) {
        log.info("Preparing notification for ticket: {}", ticket)
    }
}
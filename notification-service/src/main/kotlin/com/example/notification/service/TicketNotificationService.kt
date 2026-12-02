package com.example.notification.service

import com.example.notification.dto.TicketDto
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono

@Service
class TicketNotificationService {

    private val log = LoggerFactory.getLogger(javaClass)

    fun send(ticket: TicketDto): Mono<Void> =
        Mono.fromRunnable {
            log.info("Preparing notification for ticket: {}", ticket)
        }
}
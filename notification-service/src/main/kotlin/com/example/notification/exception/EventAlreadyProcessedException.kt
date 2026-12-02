package com.example.notification.exception

import org.springframework.http.HttpStatus

class EventAlreadyProcessedException(eventId: String) : AppException(
    code = "EVENT_ALREADY_PROCESSED",
    message = "Event already processed: $eventId",
    status = HttpStatus.CONFLICT
)
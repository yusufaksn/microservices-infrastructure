package com.example.notification.service

import com.example.notification.exception.EventAlreadyProcessedException
import com.example.notification.model.ProcessedEvent
import org.springframework.dao.DuplicateKeyException
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import java.time.Instant

@Service
class IdempotencyService(
    private val mongoTemplate: ReactiveMongoTemplate
) {

    fun claim(eventId: String): Mono<ProcessedEvent> =
        mongoTemplate.insert(
            ProcessedEvent(
                id = eventId,
                processedAt = Instant.now().toString()
            )
        ).onErrorMap(DuplicateKeyException::class.java) {
            EventAlreadyProcessedException(eventId)
        }

    fun release(eventId: String): Mono<Void> =
        mongoTemplate.remove(
            Query.query(Criteria.where("_id").`is`(eventId)),
            ProcessedEvent::class.java
        ).then()
}
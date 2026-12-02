package com.example.notification.service

import com.example.notification.model.ProcessedEvent
import org.springframework.dao.DuplicateKeyException
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Service
import java.time.Instant

import kotlinx.coroutines.reactor.awaitSingle

@Service
class IdempotencyService(
    private val mongoTemplate: ReactiveMongoTemplate
) {

    suspend fun tryClaim(eventId: String): Boolean =
        try {
            mongoTemplate.insert(
                ProcessedEvent(
                    id = eventId,
                    processedAt = Instant.now().toString()
                )
            ).awaitSingle()
            true
        } catch (e: DuplicateKeyException) {
            false
        }

    suspend fun release(eventId: String) {
        mongoTemplate.remove(
            Query.query(Criteria.where("_id").`is`(eventId)),
            ProcessedEvent::class.java
        ).awaitSingle()
    }
}
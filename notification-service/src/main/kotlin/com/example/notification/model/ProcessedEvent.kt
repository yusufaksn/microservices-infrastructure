package com.example.notification.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "processed_events")
data class ProcessedEvent(
    @Id
    val id: String? = null,

    val processedAt: String
)
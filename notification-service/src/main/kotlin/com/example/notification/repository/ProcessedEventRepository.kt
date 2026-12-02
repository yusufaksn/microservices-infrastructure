package com.example.notification.repository

import com.example.notification.model.ProcessedEvent
import org.springframework.data.mongodb.repository.ReactiveMongoRepository

interface ProcessedEventRepository : ReactiveMongoRepository<ProcessedEvent, String>
package com.example.notification.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class OutboxEventDto(
    val id: String,

    @param:JsonProperty("aggregate_type")
    val aggregateType: String? = null,

    @param:JsonProperty("aggregate_id")
    val aggregateId: String? = null,

    @param:JsonProperty("event_type")
    val eventType: String? = null,

    val payload: String,

    @param:JsonProperty("trace_id")
    val traceId: String? = null,

    @param:JsonProperty("span_id")
    val spanId: String? = null,

    val sampled: String? = null,

    @param:JsonProperty("db_committed_at")
    val dbCommittedAt: String? = null
)
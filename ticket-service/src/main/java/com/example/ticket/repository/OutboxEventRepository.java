package com.example.ticket.repository;

import java.util.UUID;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.example.ticket.model.OutboxEvent;

import reactor.core.publisher.Mono;

public interface OutboxEventRepository extends ReactiveCrudRepository<OutboxEvent, UUID> {

    Mono<OutboxEvent> findByAggregateId(String aggregateId);
}
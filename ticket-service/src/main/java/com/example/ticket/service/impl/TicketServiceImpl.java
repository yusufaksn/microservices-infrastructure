package com.example.ticket.service.impl;

import com.example.ticket.component.SecurityUtils;
import com.example.ticket.dto.TicketDto;
import com.example.ticket.exception.ServiceUnavailableException;
import com.example.ticket.mapper.TicketMapper;
import com.example.ticket.model.OutboxEvent;
import com.example.ticket.model.Ticket;
import com.example.ticket.repository.OutboxEventRepository;
import com.example.ticket.repository.TicketRepository;
import com.example.ticket.service.TicketService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.r2dbc.postgresql.codec.Json;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final SecurityUtils securityUtils;
    private final TicketMapper ticketMapper;
    private final ObjectMapper objectMapper;
    private final Tracer tracer;

    @Override
    @Transactional
    @CircuitBreaker(name = "ticket-db", fallbackMethod = "fallback")
    public Mono<TicketDto> save(TicketDto ticketDto) {

        return securityUtils.getCurrentUserId()
                .flatMap(userId -> {
                    Ticket ticket = ticketMapper.toEntity(ticketDto);
                    ticket.setAssignee(userId);

                    return ticketRepository.save(ticket);
                })
                .flatMap(ticket ->
                        outboxEventRepository.save(createOutboxEvent(ticket))
                                .thenReturn(ticket)
                )
                .map(ticketMapper::toDto);
    }

    private OutboxEvent createOutboxEvent(Ticket ticket) {

        Span currentSpan = tracer.currentSpan();

        OutboxEvent outboxEvent = new OutboxEvent();

        outboxEvent.setAggregateId(ticket.getId().toString());
        outboxEvent.setAggregateType("Ticket");
        outboxEvent.setEventType("TicketCreated");
        outboxEvent.setPayload(
                Json.of(objectMapper.valueToTree(ticket).toString())
        );

        if (currentSpan != null) {
            outboxEvent.setTraceId(currentSpan.context().traceId());
            outboxEvent.setSpanId(currentSpan.context().spanId());
            outboxEvent.setSampled(
                    currentSpan.context().sampled()
            );
        }

        return outboxEvent;
    }

    public Mono<TicketDto> fallback(TicketDto ticketDto, Throwable ex) {

        log.error("Ticket operation failed.", ex);

        return Mono.error(
                new ServiceUnavailableException(
                        "Ticket service is temporarily unavailable. Please try again later."
                )
        );
    }
}

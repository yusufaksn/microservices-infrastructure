package com.example.ticket.service;

import com.example.ticket.component.SecurityUtils;
import com.example.ticket.dto.TicketDto;
import com.example.ticket.model.OutboxEvent;
import com.example.ticket.model.PriorityType;
import com.example.ticket.model.Ticket;
import com.example.ticket.model.TicketStatus;
import com.example.ticket.repository.OutboxEventRepository;
import com.example.ticket.repository.TicketRepository;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
class TicketServiceImplIntegrationTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private static final UUID USER_ID =
            UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    private static final String TRACE_ID =
            "0123456789abcdef0123456789abcdef";

    private static final String SPAN_ID =
            "0123456789abcdef";

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SecurityUtils securityUtils;

    @MockBean
    private Tracer tracer;

    private UUID savedTicketId;

    @BeforeEach
    void setUp() {
        when(securityUtils.getCurrentUserId())
                .thenReturn(Mono.just(USER_ID.toString()));

        Span span = mock(Span.class);
        TraceContext traceContext = mock(TraceContext.class);

        when(tracer.currentSpan()).thenReturn(span);
        when(span.context()).thenReturn(traceContext);

        when(traceContext.traceId()).thenReturn(TRACE_ID);
        when(traceContext.spanId()).thenReturn(SPAN_ID);
        when(traceContext.sampled()).thenReturn(true);
    }

    @AfterEach
    void cleanUp() {
        if (savedTicketId == null) {
            return;
        }

        outboxEventRepository
                .findByAggregateId(savedTicketId.toString())
                .flatMap(outboxEventRepository::delete)
                .then(ticketRepository.deleteById(savedTicketId))
                .block(TIMEOUT);
    }

    @Test
    void shouldSaveTicketAndOutboxEvent() throws Exception {

        // Arrange
        TicketDto request = TicketDto.builder()
                .description("Integration test ticket")
                .notes("Test ticket notes")
                .priorityType("HIGH")
                .ticketStatus("OPEN")
                .build();

        // Act
        TicketDto response = ticketService.save(request)
                .block(TIMEOUT);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isNotBlank();

        savedTicketId = UUID.fromString(response.getId());

        Ticket ticket = ticketRepository.findById(savedTicketId)
                .block(TIMEOUT);

        assertThat(ticket).isNotNull();

        assertThat(ticket.getDescription())
                .isEqualTo("Integration test ticket");

        assertThat(ticket.getNotes())
                .isEqualTo("Test ticket notes");

        assertThat(ticket.getAssignee())
                .isEqualTo(USER_ID.toString());

        assertThat(ticket.getPriorityType())
                .isEqualTo(PriorityType.HIGH);

        assertThat(ticket.getTicketStatus())
                .isEqualTo(TicketStatus.OPEN);

        OutboxEvent event = outboxEventRepository
                .findByAggregateId(savedTicketId.toString())
                .block(TIMEOUT);

        assertThat(event).isNotNull();

        assertThat(event.getAggregateType())
                .isEqualTo("Ticket");

        assertThat(event.getAggregateId())
                .isEqualTo(savedTicketId.toString());

        assertThat(event.getEventType())
                .isEqualTo("TicketCreated");

        assertThat(
                objectMapper
                        .readTree(event.getPayload().asString())
                        .path("description")
                        .asText()
        ).isEqualTo("Integration test ticket");

        assertThat(event.getTraceId())
                .isEqualTo(TRACE_ID);

        assertThat(event.getSpanId())
                .isEqualTo(SPAN_ID);

        assertThat(event.getSampled())
                .isTrue();
    }
}
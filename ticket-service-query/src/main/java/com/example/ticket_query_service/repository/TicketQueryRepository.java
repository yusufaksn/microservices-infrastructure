package com.example.ticket_query_service.repository;

import com.example.ticket_query_service.model.Ticket;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface TicketQueryRepository extends ReactiveCrudRepository<Ticket, String> {

    @Query("""
        SELECT
            id,
            description,
            notes,
            assignee,
            ticket_date,
            priority_type,
            ticket_status,
            created_at,
            updated_at
        FROM tickets
        ORDER BY created_at DESC, id DESC
        LIMIT :size OFFSET :offset
        """)
    Flux<Ticket> findPage(
            @Param("size") int size,
            @Param("offset") long offset
    );

    @Query("""
            SELECT COUNT(*)
            FROM tickets
            """)
    Mono<Long> countAll();
}
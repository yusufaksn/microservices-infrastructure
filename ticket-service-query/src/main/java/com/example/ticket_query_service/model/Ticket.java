package com.example.ticket_query_service.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Table("tickets")
@Getter
@NoArgsConstructor
public class Ticket {

    @Id
    @Column
    private UUID id;

    private String description;

    private String notes;

    private String assignee;

    @Column("ticket_date")
    private LocalDateTime ticketDate;

    @Column("priority_type")
    private PriorityType priorityType;

    @Column("ticket_status")
    private TicketStatus ticketStatus;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;
}
package com.example.ticket.model;

import java.time.LocalDateTime;

import lombok.EqualsAndHashCode;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = false)
@Table("tickets")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Ticket extends BaseEntityModel {

    @Column("description")
    private String description;

    @Column("notes")
    private String notes;

    @Column("assignee")
    private String assignee;

    @Column("ticket_date")
    private LocalDateTime ticketDate;

    @Column("priority_type")
    private PriorityType priorityType;

    @Column("ticket_status")
    private TicketStatus ticketStatus;
}
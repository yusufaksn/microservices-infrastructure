package com.example.ticket_query_service.exception;


public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(String id) {
        super("Ticket not found with id: " + id);
    }
}
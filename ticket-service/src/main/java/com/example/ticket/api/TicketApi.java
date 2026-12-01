package com.example.ticket.api;

import com.example.ticket.dto.ApiResponse;
import com.example.ticket.dto.TicketDto;
import com.example.ticket.service.TicketService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Mono;

@RequestMapping("/api/v1/tickets")
@RestController
@RequiredArgsConstructor
public class TicketApi {

    private final TicketService ticketService;

    @PostMapping
    public Mono<ResponseEntity<ApiResponse<TicketDto>>> createTicket(
            @Valid @RequestBody TicketDto ticketDto
    ) {
        return ticketService.save(ticketDto)
                .map(ticket -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(ApiResponse.success(
                                "Ticket created successfully.",
                                ticket
                        )));
    }
}
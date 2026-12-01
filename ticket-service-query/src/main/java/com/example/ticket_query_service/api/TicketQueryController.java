package com.example.ticket_query_service.api;

import com.example.ticket_query_service.dto.ApiResponse;
import com.example.ticket_query_service.dto.PagedResult;
import com.example.ticket_query_service.dto.TicketDto;
import com.example.ticket_query_service.service.TicketQueryService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketQueryController {

    private final TicketQueryService ticketQueryService;

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<TicketDto>>> getTicketById(
            @PathVariable String id) {

        return ticketQueryService.getTicketById(id)
                .map(ticket -> ResponseEntity.ok(
                        ApiResponse.success(
                                "Ticket retrieved successfully.",
                                ticket
                        )
                ));
    }

    @GetMapping
    public Mono<ResponseEntity<ApiResponse<PagedResult<TicketDto>>>> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ticketQueryService.getAll(page, size)
                .map(result -> ResponseEntity.ok(
                        ApiResponse.success(
                                "Tickets retrieved successfully.",
                                result
                        )
                ));
    }
}
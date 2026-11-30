package com.example.ticket.service;

import com.example.ticket.dto.TicketDto;
import reactor.core.publisher.Mono;

public interface TicketService {

    Mono<TicketDto> save(TicketDto ticketDto);
}
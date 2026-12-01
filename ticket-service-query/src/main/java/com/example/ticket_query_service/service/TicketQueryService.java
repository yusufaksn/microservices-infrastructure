package com.example.ticket_query_service.service;

import com.example.ticket_query_service.exception.TicketNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.example.ticket_query_service.dto.PagedResult;
import com.example.ticket_query_service.dto.TicketDto;
import com.example.ticket_query_service.dto.TicketMapper;
import com.example.ticket_query_service.repository.TicketQueryRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class TicketQueryService {

    private final TicketQueryRepository ticketQueryRepository;
    private final TicketMapper ticketMapper;
    private final RedisService redisService;

    public Mono<PagedResult<TicketDto>> getAll(int page, int size) {

        if (page < 0 || size <= 0) {
            return Mono.error(
                    new IllegalArgumentException("Invalid pagination parameters")
            );
        }

        return redisService.getTicketsByPageFromRedis(page, size)

                .filter(tickets -> !tickets.isEmpty())

                .map(cachedTickets -> {
                    Page<TicketDto> redisPage = new PageImpl<>(
                            cachedTickets,
                            PageRequest.of(page, size),
                            cachedTickets.size()
                    );

                    return PagedResult.from(redisPage);
                })

                .switchIfEmpty(Mono.defer(() ->
                        Mono.zip(
                                        ticketQueryRepository.findPage(
                                                        size,
                                                        (long) page * size
                                                )
                                                .map(ticketMapper::toDto)
                                                .collectList(),

                                        ticketQueryRepository.countAll()
                                )
                                .map(result -> new PageImpl<>(
                                        result.getT1(),
                                        PageRequest.of(page, size),
                                        result.getT2()
                                ))
                                .flatMap(dbPage ->
                                        redisService.cacheTicketsAsync(page, size, dbPage)
                                                .thenReturn(PagedResult.from(dbPage))
                                )
                ));
    }

    public Mono<TicketDto> getTicketById(String id) {

        return redisService.getTicketFromRedis(id)
                .onErrorResume(error -> Mono.empty())
                .switchIfEmpty(Mono.defer(() ->
                        ticketQueryRepository.findById(id)
                                .map(ticketMapper::toDto)
                                .switchIfEmpty(Mono.error(
                                        new TicketNotFoundException(id)
                                ))
                                .flatMap(ticket ->
                                        redisService.cacheTicket(ticket)
                                                .onErrorResume(error -> Mono.empty())
                                                .thenReturn(ticket)
                                )
                ));
    }
}
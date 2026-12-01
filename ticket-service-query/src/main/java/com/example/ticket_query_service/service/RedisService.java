package com.example.ticket_query_service.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import com.example.ticket_query_service.dto.TicketDto;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

    private final ReactiveStringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final RedisScript<String> cacheTicketsPageScript;
    private final RedisScript<List> getTicketsPageScript;

    private static final long TTL_SECONDS = 300;
    private static final String TICKET_PREFIX = "tickets:";

    public Mono<Void> cacheTicketsAsync(int page, int size, Page<TicketDto> result) {

        if (result == null || result.isEmpty()) {
            return Mono.empty();
        }

        String pageKey = "ticket-pages:" + page + ":" + size;

        return Mono.fromCallable(() -> {

                    List<TicketDto> tickets = result.getContent();

                    String idsCsv = tickets.stream()
                            .map(ticket -> String.valueOf(ticket.id()))
                            .collect(Collectors.joining(","));

                    List<Object> args = new ArrayList<>();

                    args.add(String.valueOf(TTL_SECONDS));
                    args.add(idsCsv);

                    for (TicketDto ticket : tickets) {
                        args.add(TICKET_PREFIX + ticket.id());
                        args.add(objectMapper.writeValueAsString(ticket));
                    }

                    return args.toArray(new Object[0]);

                })
                .flatMapMany(args ->
                        redisTemplate.execute(
                                cacheTicketsPageScript,
                                List.of(pageKey),
                                Arrays.asList(args)
                        )
                )
                .then()
                .doOnSuccess(ignored ->
                        log.debug("Successfully cached page {} with size {}", page, size)
                )
                .doOnError(error ->
                        log.error("Redis cache write failed for page {} size {}", page, size, error)
                )
                .onErrorResume(error -> Mono.empty());
    }

    public Mono<List<TicketDto>> getTicketsByPageFromRedis(int page, int size) {

        String pageKey = "ticket-pages:" + page + ":" + size;

        return redisTemplate.execute(
                        getTicketsPageScript,
                        List.of(pageKey),
                        Collections.singletonList(TICKET_PREFIX)
                )
                .next()
                .flatMap(rawJsonList ->
                        Mono.fromCallable(() -> {

                            List<TicketDto> tickets = new ArrayList<>();

                            for (Object json : rawJsonList) {
                                if (json != null) {
                                    tickets.add(
                                            objectMapper.readValue(
                                                    json.toString(),
                                                    TicketDto.class
                                            )
                                    );
                                }
                            }

                            return tickets;
                        })
                )
                .filter(tickets -> !tickets.isEmpty())
                .doOnError(error ->
                        log.warn(
                                "Redis read failed for page {} size {}, falling back to DB",
                                page, size, error
                        )
                )
                .onErrorResume(error -> Mono.empty());
    }


    public Mono<TicketDto> getTicketFromRedis(String id) {

        return redisTemplate.opsForValue()
                .get(TICKET_PREFIX + id)
                .flatMap(json ->
                        Mono.fromCallable(() ->
                                objectMapper.readValue(json, TicketDto.class)
                        )
                );
    }

    public Mono<Void> cacheTicket(TicketDto ticket) {

        return Mono.fromCallable(() ->
                        objectMapper.writeValueAsString(ticket)
                )
                .flatMap(json ->
                        redisTemplate.opsForValue().set(
                                TICKET_PREFIX + ticket.id(),
                                json,
                                java.time.Duration.ofSeconds(TTL_SECONDS)
                        )
                )
                .then();
    }
}
package com.example.ticket.mapper;

import com.example.ticket.dto.TicketDto;
import com.example.ticket.model.Ticket;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TicketMapper {

    @Mapping(
            target = "id",
            expression = "java(ticket.getId() == null ? null : ticket.getId().toString())"
    )
    TicketDto toDto(Ticket ticket);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Ticket toEntity(TicketDto dto);
}
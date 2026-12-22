package com.vixprojects.tickets.domain.mappers;

import com.vixprojects.tickets.domain.CreateEventRequest;
import com.vixprojects.tickets.domain.UpdateEventRequest;
import com.vixprojects.tickets.domain.UpdateTicketTypeRequest;
import com.vixprojects.tickets.domain.dtos.*;
import com.vixprojects.tickets.domain.entities.Event;
import com.vixprojects.tickets.domain.entities.TicketType;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {
    CreateEventRequest fromDto(CreateEventRequestDto dto);
    CreateEventResponseDto toDto(Event event);

    ListEventResponseDto toListEventResponseDto(Event event);
    ListTicketTypeResponseDto toDto(TicketType ticketType);

    GetEventDetailsResponseDto toGetEventDetailsResponseDto(Event event);
    GetEventDetailsTicketTypeResponseDto toGetEventTicketTypeResponseDto(TicketType ticketType);

    UpdateTicketTypeRequest fromDto(UpdateTicketTypeRequestDto dto);
    UpdateEventRequest fromDto(UpdateEventRequestDto dto);
    UpdateTicketTypeResponseDto toUpdateTicketTypeResponseDto(TicketType ticketType);
    UpdateEventResponseDto toUpdateEventResponseDto(Event event);

    ListPublishedEventResponseDto toListPublishedEventResponseDto(Event event);
    GetPublishedEventDetailsResponseDto toGetPublishedEventDetailsResponseDto(Event event);
    GetPublishedEventDetailsTicketTypeResponseDto toGetPublishedEventDetailsTicketTypeResponseDto(TicketType ticketType);
}

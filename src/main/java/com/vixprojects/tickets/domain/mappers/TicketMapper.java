package com.vixprojects.tickets.domain.mappers;

import com.vixprojects.tickets.domain.dtos.*;
import com.vixprojects.tickets.domain.entities.Ticket;
import com.vixprojects.tickets.domain.entities.TicketType;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TicketMapper {

    ListTicketResponseDto toListTicketResponseDto(Ticket ticket);
    ListTicketTicketTypeResponseDto toListTicketTicketTypeResponseDto(TicketType ticketType);

    PurchaseTicketResponseDto toPurchaseTicketResponseDto(Ticket ticket);
    PurchaseTicketTypeResponseDto toPurchaseTicketTypeResponseDto(TicketType ticketType);

    GetTicketResponseDto toGetTicketResponseDto(Ticket ticket);
    GetTicketTicketTypeResponseDto toGetTicketTicketTypeResponseDto(TicketType ticketType);
}

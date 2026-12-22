package com.vixprojects.tickets.domain.mappers;

import com.vixprojects.tickets.domain.dtos.TicketValidationResponseDto;
import com.vixprojects.tickets.domain.entities.TicketValidation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class TicketValidationMapper {
    @Mapping(target = "ticketId", source = "ticket.id")
    public abstract TicketValidationResponseDto toTicketValidationResponseDto(TicketValidation ticketValidation);
}

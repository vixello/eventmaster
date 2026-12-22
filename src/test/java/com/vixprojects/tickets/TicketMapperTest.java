
package com.vixprojects.tickets;

import com.vixprojects.tickets.domain.dtos.ListTicketResponseDto;
import com.vixprojects.tickets.domain.entities.Ticket;
import com.vixprojects.tickets.domain.entities.TicketStatusEnum;
import com.vixprojects.tickets.domain.mappers.TicketMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TicketMapperTest {

    private final TicketMapper ticketMapper =
            Mappers.getMapper(TicketMapper.class);

    @Test
    void shouldMapTicketToListTicketResponseDto() {
        UUID ticketId = UUID.randomUUID();

        Ticket ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setStatus(TicketStatusEnum.PURCHASED);

        ListTicketResponseDto result =
                ticketMapper.toListTicketResponseDto(ticket);

        assertNotNull(result);
        assertEquals(ticketId, result.getId());
        assertEquals(TicketStatusEnum.PURCHASED, result.getStatus());
    }
}

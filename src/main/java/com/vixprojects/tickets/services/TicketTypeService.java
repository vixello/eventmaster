package com.vixprojects.tickets.services;

import com.vixprojects.tickets.domain.dtos.PurchaseTicketTypeCartRequestDto;
import com.vixprojects.tickets.domain.entities.Ticket;

import java.util.List;
import java.util.UUID;

public interface TicketTypeService {
    List<Ticket> purchaseTicketsCart(UUID userId, PurchaseTicketTypeCartRequestDto requestDto);
}

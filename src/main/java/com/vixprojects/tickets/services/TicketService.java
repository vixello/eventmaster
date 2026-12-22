package com.vixprojects.tickets.services;

import com.vixprojects.tickets.domain.entities.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface TicketService {
    Page<Ticket> listTicketsForUser(UUID purchaserId, Pageable pageable);
    Optional<Ticket> getTicketForUser(UUID ticketId, UUID purchaserId);
}

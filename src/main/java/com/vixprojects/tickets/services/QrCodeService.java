package com.vixprojects.tickets.services;

import com.vixprojects.tickets.domain.entities.QrCode;
import com.vixprojects.tickets.domain.entities.Ticket;

import java.util.UUID;

public interface QrCodeService {

    QrCode generateQrCode(Ticket ticket);
    byte[] getQrCodeImageForUserAndTicket(UUID userId, UUID ticketId);
}

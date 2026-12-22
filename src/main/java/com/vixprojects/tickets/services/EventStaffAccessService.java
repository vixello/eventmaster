package com.vixprojects.tickets.services;

import java.util.UUID;

public interface EventStaffAccessService {

    void requireTicketValidationAccess(
            UUID userId,
            UUID organizerId,
            UUID eventId
    );
}
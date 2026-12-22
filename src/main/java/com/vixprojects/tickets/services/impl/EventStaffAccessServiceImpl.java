package com.vixprojects.tickets.services.impl;

import com.vixprojects.tickets.domain.entities.EventStaffRole;
import com.vixprojects.tickets.domain.entities.MembershipStatus;
import com.vixprojects.tickets.repositories.EventStaffAssignmentRepository;
import com.vixprojects.tickets.services.EventStaffAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.security.access.AccessDeniedException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventStaffAccessServiceImpl implements EventStaffAccessService {
    private final EventStaffAssignmentRepository assignmentRepository;

    @Override
    public void requireTicketValidationAccess(UUID userId, UUID organizerId, UUID eventId) {
        boolean hasAccess = assignmentRepository.existsByUser_IdAndEvent_IdAndEvent_Organizer_IdAndStatusAndRole(
                userId,
                eventId,
                organizerId,
                MembershipStatus.ACTIVE,
                EventStaffRole.TICKET_VALIDATOR
        );

        if (!hasAccess) {
            throw new AccessDeniedException(
                    "You are not authorized to validate tickets for this event"
            );
        }
    }
}

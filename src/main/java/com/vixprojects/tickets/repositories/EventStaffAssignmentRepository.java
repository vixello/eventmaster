package com.vixprojects.tickets.repositories;

import com.vixprojects.tickets.domain.entities.EventStaffAssignment;
import com.vixprojects.tickets.domain.entities.EventStaffRole;
import com.vixprojects.tickets.domain.entities.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface  EventStaffAssignmentRepository extends JpaRepository<EventStaffAssignment, UUID> {
    boolean existsByUser_IdAndEvent_IdAndEvent_Organizer_IdAndStatusAndRole(UUID userId,
                                                                            UUID eventId,
                                                                            UUID organizerId,
                                                                            MembershipStatus status,
                                                                            EventStaffRole role);
}

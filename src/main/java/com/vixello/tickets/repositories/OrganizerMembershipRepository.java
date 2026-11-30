package com.vixello.tickets.repositories;

import com.vixello.tickets.domain.entities.MembershipStatus;
import com.vixello.tickets.domain.entities.OrganizerMembership;
import com.vixello.tickets.domain.entities.OrganizerRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface OrganizerMembershipRepository extends JpaRepository<OrganizerMembership, UUID> {

    boolean existsByUser_IdAndOrganizer_IdAndStatusAndRoleIn(
        UUID userId, UUID organizerId, MembershipStatus status, Collection<OrganizerRole> roles
    );

    Page<OrganizerMembership> findAllByUser_IdAndStatus(UUID userId, MembershipStatus status, Pageable pageable);
}

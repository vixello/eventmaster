package com.vixello.tickets.domain.mappers;

import com.vixello.tickets.domain.dtos.*;
import com.vixello.tickets.domain.entities.Organizer;
import com.vixello.tickets.domain.entities.OrganizerMembership;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrganizerMembershipMapper {

    ListOrganizerMembershipOrganizerResponseDto toDto(Organizer organizer);
    ListOrganizerMembershipResponseDto toDto(OrganizerMembership organizerMembership);
}

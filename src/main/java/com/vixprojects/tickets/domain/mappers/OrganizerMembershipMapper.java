package com.vixprojects.tickets.domain.mappers;

import com.vixprojects.tickets.domain.dtos.*;
import com.vixprojects.tickets.domain.entities.Organizer;
import com.vixprojects.tickets.domain.entities.OrganizerMembership;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrganizerMembershipMapper {

    ListOrganizerMembershipOrganizerResponseDto toDto(Organizer organizer);
    ListOrganizerMembershipResponseDto toDto(OrganizerMembership organizerMembership);
}

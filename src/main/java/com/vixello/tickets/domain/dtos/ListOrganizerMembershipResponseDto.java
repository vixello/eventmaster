package com.vixello.tickets.domain.dtos;

import com.vixello.tickets.domain.entities.OrganizerRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListOrganizerMembershipResponseDto {
    private UUID id;
    private ListOrganizerMembershipOrganizerResponseDto organizer;
    private OrganizerRole role;
}

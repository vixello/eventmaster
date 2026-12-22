package com.vixprojects.tickets.domain.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseTicketResponseDto {
    private UUID id;
    private String name;
    private PurchaseTicketTypeResponseDto ticketType;
}

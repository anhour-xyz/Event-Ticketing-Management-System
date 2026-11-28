package com.anhour.tickets.services.impl;

import com.anhour.tickets.domain.entities.*;
import com.anhour.tickets.repositories.*;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class TicketValidationServiceImplTest {
    @Test
    void rejectsCancelledAndPreviouslyUsedTickets() {
        TicketValidationRepository validations = mock(TicketValidationRepository.class);
        TicketRepository tickets = mock(TicketRepository.class);
        QrCodeRepository codes = mock(QrCodeRepository.class);
        var service = new TicketValidationServiceImpl(validations, codes, tickets);
        Ticket ticket = new Ticket();
        ticket.setId(UUID.randomUUID());
        ticket.setStatus(TicketStatusEnum.CANCELLED);
        when(tickets.findByIdWithLock(ticket.getId())).thenReturn(Optional.of(ticket));
        when(validations.save(any())).thenAnswer(call -> call.getArgument(0));

        assertEquals(TicketValidationStatusEnum.INVALID,
            service.validateTicketManually(ticket.getId()).getStatus());

        ticket.setStatus(TicketStatusEnum.PURCHASED);
        when(validations.existsByTicketIdAndStatus(ticket.getId(), TicketValidationStatusEnum.VALID))
            .thenReturn(true);
        assertEquals(TicketValidationStatusEnum.INVALID,
            service.validateTicketManually(ticket.getId()).getStatus());
    }

    @Test
    void acceptsUnusedTicketAndLocksSameTicketForQrAndManualEntry() {
        TicketValidationRepository validations = mock(TicketValidationRepository.class);
        TicketRepository tickets = mock(TicketRepository.class);
        QrCodeRepository codes = mock(QrCodeRepository.class);
        var service = new TicketValidationServiceImpl(validations, codes, tickets);
        Ticket ticket = new Ticket();
        ticket.setId(UUID.randomUUID());
        ticket.setStatus(TicketStatusEnum.PURCHASED);
        QrCode code = new QrCode();
        code.setId(UUID.randomUUID());
        code.setTicket(ticket);
        when(codes.findByIdAndStatus(code.getId(), QRCodeStatusEnum.ACTIVE)).thenReturn(Optional.of(code));
        when(tickets.findByIdWithLock(ticket.getId())).thenReturn(Optional.of(ticket));
        when(validations.save(any())).thenAnswer(call -> call.getArgument(0));

        TicketValidation result = service.validateTicketByQrCode(code.getId());
        assertEquals(TicketValidationStatusEnum.VALID, result.getStatus());
        assertNotNull(result.getName());
        service.validateTicketManually(ticket.getId());
        verify(tickets, times(2)).findByIdWithLock(ticket.getId());
    }
}

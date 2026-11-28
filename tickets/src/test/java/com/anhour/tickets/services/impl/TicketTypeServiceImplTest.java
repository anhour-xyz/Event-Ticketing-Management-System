package com.anhour.tickets.services.impl;

import com.anhour.tickets.domain.entities.*;
import com.anhour.tickets.repositories.*;
import com.anhour.tickets.services.QrCodeService;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class TicketTypeServiceImplTest {
    @Test
    void enforcesPublicationAndSalesWindowBeforeIssuingTickets() {
        var types = mock(TicketTypeRepository.class);
        var users = mock(UserRepository.class);
        var tickets = mock(TicketRepository.class);
        var qrCodes = mock(QrCodeService.class);
        var service = new TicketTypeServiceImpl(types, users, tickets, qrCodes);
        UUID userId = UUID.randomUUID();
        TicketType type = new TicketType();
        type.setId(UUID.randomUUID());
        type.setTotalAvailable(10);
        Event event = new Event();
        type.setEvent(event);
        when(users.findById(userId)).thenReturn(Optional.of(new User()));
        when(types.findByIdWithLock(type.getId())).thenReturn(Optional.of(type));

        event.setStatus(EventStatusEnum.DRAFT);
        assertThrows(IllegalArgumentException.class, () -> service.purchaseTicket(userId, type.getId()));
        event.setStatus(EventStatusEnum.PUBLISHED);
        event.setSalesStart(LocalDateTime.now().plusDays(1));
        assertThrows(IllegalArgumentException.class, () -> service.purchaseTicket(userId, type.getId()));
        event.setSalesStart(LocalDateTime.now().minusDays(2));
        event.setSalesEnd(LocalDateTime.now().minusDays(1));
        assertThrows(IllegalArgumentException.class, () -> service.purchaseTicket(userId, type.getId()));
        verify(tickets, never()).save(any());
        verifyNoInteractions(qrCodes);

        event.setSalesEnd(LocalDateTime.now().plusDays(1));
        when(tickets.save(any())).thenAnswer(call -> call.getArgument(0));
        assertEquals(TicketStatusEnum.PURCHASED, service.purchaseTicket(userId, type.getId()).getStatus());
        verify(qrCodes).generateQrCode(any());
    }
}

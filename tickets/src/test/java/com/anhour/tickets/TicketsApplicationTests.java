package com.anhour.tickets;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import com.anhour.tickets.domain.entities.*;
import com.anhour.tickets.repositories.*;
import com.anhour.tickets.services.*;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TicketsApplicationTests {

    @MockitoBean
    JwtDecoder jwtDecoder;
    @Autowired UserRepository users;
    @Autowired EventRepository events;
    @Autowired TicketTypeService ticketTypes;
    @Autowired TicketService tickets;
    @Autowired TicketValidationService validations;
    @Autowired QrCodeRepository qrCodes;
    @Autowired PlatformTransactionManager transactionManager;

    @Test
    void simultaneousQrAndManualValidationAllowOnlyOneAdmission() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID typeId = new TransactionTemplate(transactionManager).execute(status -> {
            User user = new User();
            user.setId(userId);
            user.setName("Regression test");
            user.setEmail(userId + "@example.com");
            user = users.save(user);
            Event event = new Event();
            event.setName("Regression event");
            event.setVenue("Test venue");
            event.setStart(LocalDateTime.now().plusDays(1));
            event.setEnd(LocalDateTime.now().plusDays(2));
            event.setStatus(EventStatusEnum.PUBLISHED);
            event.setOrganizer(user);
            TicketType type = new TicketType();
            type.setName("Admission");
            type.setPrice(1.0);
            type.setTotalAvailable(10);
            type.setEvent(event);
            event.getTicketTypes().add(type);
            events.saveAndFlush(event);
            return type.getId();
        });
        Ticket ticket = ticketTypes.purchaseTicket(userId, typeId);
        UUID codeId = qrCodes.findByTicketIdAndTicketPurchaserId(ticket.getId(), userId).orElseThrow().getId();
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            Future<TicketValidationStatusEnum> manual = executor.submit(() -> {
                ready.countDown();
                assertTrue(start.await(5, TimeUnit.SECONDS));
                return validations.validateTicketManually(ticket.getId()).getStatus();
            });
            Future<TicketValidationStatusEnum> scan = executor.submit(() -> {
                ready.countDown();
                assertTrue(start.await(5, TimeUnit.SECONDS));
                return validations.validateTicketByQrCode(codeId).getStatus();
            });
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            var results = java.util.List.of(manual.get(10, TimeUnit.SECONDS), scan.get(10, TimeUnit.SECONDS));
            assertEquals(1, results.stream().filter(s -> s == TicketValidationStatusEnum.VALID).count());
            assertEquals(1, results.stream().filter(s -> s == TicketValidationStatusEnum.INVALID).count());
        }
        Ticket cancelled = ticketTypes.purchaseTicket(userId, typeId);
        tickets.cancelTicketForUser(userId, cancelled.getId());
        assertEquals(TicketValidationStatusEnum.INVALID,
            validations.validateTicketManually(cancelled.getId()).getStatus());
    }

	@Test
	void contextLoads() {
	}

}

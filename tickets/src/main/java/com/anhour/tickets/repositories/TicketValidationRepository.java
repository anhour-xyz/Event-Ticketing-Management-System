package com.anhour.tickets.repositories;

import com.anhour.tickets.domain.entities.TicketValidation;
import com.anhour.tickets.domain.entities.TicketValidationStatusEnum;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketValidationRepository extends JpaRepository<TicketValidation, UUID> {
    boolean existsByTicketIdAndStatus(UUID ticketId,
        TicketValidationStatusEnum status);
}

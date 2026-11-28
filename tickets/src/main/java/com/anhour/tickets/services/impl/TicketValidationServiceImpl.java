package com.anhour.tickets.services.impl;
import com.anhour.tickets.domain.entities.QRCodeStatusEnum;
import com.anhour.tickets.domain.entities.TicketStatusEnum;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.util.UUID;
import com.anhour.tickets.domain.entities.QrCode;
import com.anhour.tickets.domain.entities.Ticket;
import com.anhour.tickets.domain.entities.TicketValidation;
import com.anhour.tickets.domain.entities.TicketValidationMethod;
import com.anhour.tickets.domain.entities.TicketValidationStatusEnum;
import com.anhour.tickets.exceptions.QrCodeNotFoundException;
import com.anhour.tickets.exceptions.TicketNotFoundException;
import com.anhour.tickets.repositories.QrCodeRepository;
import com.anhour.tickets.repositories.TicketRepository;
import com.anhour.tickets.repositories.TicketValidationRepository;
import lombok.AllArgsConstructor;
import com.anhour.tickets.services.TicketValidationService;

@Service
@AllArgsConstructor
@Transactional
public class TicketValidationServiceImpl implements TicketValidationService{
    
    private final TicketValidationRepository ticketValidationRepository;
    private final QrCodeRepository qrCodeRepository;
    private final TicketRepository ticketRepository;

    @Override
  public TicketValidation validateTicketByQrCode(UUID qrCodeId) {
    QrCode qrCode = qrCodeRepository.findByIdAndStatus(qrCodeId, QRCodeStatusEnum.ACTIVE)
        .orElseThrow(() -> new QrCodeNotFoundException(
            String.format(
                "QR Code with ID %s was not found", qrCodeId
            )
        ));

    Ticket ticket = ticketRepository.findByIdWithLock(qrCode.getTicket().getId())
        .orElseThrow(TicketNotFoundException::new);

    return validateTicket(ticket, TicketValidationMethod.QR_SCAN);
  }

  private TicketValidation validateTicket(Ticket ticket,
      TicketValidationMethod ticketValidationMethod) {
    TicketValidation ticketValidation = new TicketValidation();
    ticketValidation.setTicket(ticket);
    ticketValidation.setValidationMethod(ticketValidationMethod);
    ticketValidation.setName(ticketValidationMethod.name());

    boolean alreadyUsed = ticketValidationRepository.existsByTicketIdAndStatus(
        ticket.getId(), TicketValidationStatusEnum.VALID);
    TicketValidationStatusEnum ticketValidationStatus =
        TicketStatusEnum.PURCHASED.equals(ticket.getStatus())
            && !alreadyUsed ? TicketValidationStatusEnum.VALID : TicketValidationStatusEnum.INVALID;

    ticketValidation.setStatus(ticketValidationStatus);

    return ticketValidationRepository.save(ticketValidation);
  }

  @Override
  public TicketValidation validateTicketManually(UUID ticketId) {
    Ticket ticket = ticketRepository.findByIdWithLock(ticketId)
        .orElseThrow(TicketNotFoundException::new);
    return validateTicket(ticket, TicketValidationMethod.MANUAL);
  }
        
}

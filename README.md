# Event Ticketing & Management System 🎫

## Overview:
A web-based platform enabling users to create events, manage ticket sales and generate QR coded tickets for attendees, streamlining the event management and ticket distribution process
<br>

<ins> Tech Stack: Java, Spring Boot, Spring Security, PostgreSQL, Rest APIs, React, Docker </ins>

<br>

Users:

- Event Organizer:
  1. Create and configure the new event with details like date, venue, and ticket types so that can sell tickets to attendees.
     
     Metrics:
     - Can put event name, time, location, and venue, etc.
     - Can set up multiple ticket types with different prices.
     - Can specify total available tickets per type.
     - Event appears on platform after creation.
     
  2. Monitor and manage the ticket sales, so that can track revenue and attendees.

     Metrics:
     - Dashboard display sales metrics.
     - Can view purchase details.
     - System prevents overselling of tickets.
     - System automatically stop at specified end date
     

- Event Goner:
  1. Buy the correct ticket so that can attend and enjoy the events.

     Metrics:
     - Can search for event on platform.
     - Can browse and select different ticket types available.
     - Can purchase the chosen ticket type smoothly.

- Event Staff:
  1. Scan attendees' QR codes at entry so that can verify ticket authentically.

     Metrics:
     - Can scan QR Codes using mobile device.
     - Can display the ticket validity instantly.
     - Can prevent duplicate ticket use.
     - Can manually enter the code if QR Scan fails.

<br>

Definitions:

1. Event: A planned occasion with specific time, date, location, and venue that requires ticketing for attendence management.
2. Ticket: A digital or physical documents that grants holder access to an event, containing event details and unique QR code for validation.
3. QR Code: A machine readable code consisting of black and white squares, used to store ticket information and verify authenticity at every event entry.

## Domain Modeling:

<img width="943" height="918" alt="3df6db65e1c40d287060f4c3ea5d6416" src="https://github.com/user-attachments/assets/23552830-ce60-4d11-a898-db59a1226a5d" />


## System Design:


RestAPIs Design:

https://github.com/anhour-xyz/event-ticketing-management-system/blob/main/RestAPIs
<br>

Architecture Design:

<img width="2430" height="1316" alt="2260cf858817bbeadfac919c0f793d5a" src="https://github.com/user-attachments/assets/498f5c66-8ee7-4ffa-ad27-fbbdbf4f7070" />


## System Workflow

```mermaid
flowchart TD
    subgraph publish [ ]
        direction LR
        A["Organizer publishes event"] -.- A1["EventService<br/>Event, TicketType"]
    end
    subgraph browse [ ]
        direction LR
        B["Attendee browses events and completes mock checkout"] -.- B1["EventService handles browsing<br/>Event, TicketType"]
    end
    subgraph availability [ ]
        direction LR
        C{"Sales open and tickets available?"} -.- C1["TicketTypeService<br/>Event, TicketType, Ticket"]
    end
    subgraph issue [ ]
        direction LR
        E["Issue ticket and QR code"] -.- E1["TicketTypeService, QrCodeService<br/>User, Ticket, QrCode"]
    end
    subgraph scan [ ]
        direction LR
        F["Staff scans QR code or enters ticket ID"] -.- F1["TicketValidationController"]
    end
    subgraph validate [ ]
        direction LR
        G{"Valid and unused ticket?"} -.- G1["TicketValidationService<br/>QrCode, Ticket, TicketValidation"]
    end

    publish --> browse --> availability
    availability -->|No| D["Reject purchase"]
    availability -->|Yes| issue
    issue --> scan --> validate
    validate -->|Yes| H["Record successful check-in"]
    validate -->|No| I["Reject check-in"]

    classDef detail stroke-dasharray: 4 3;
    class A1,B1,C1,E1,F1,G1 detail;
    classDef row fill:none,stroke:none;
    class publish,browse,availability,issue,scan,validate row;
```

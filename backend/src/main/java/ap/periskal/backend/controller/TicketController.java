package ap.periskal.backend.controller;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.TicketDTO;
import ap.periskal.backend.model.Ticket;
import ap.periskal.backend.service.TicketService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/help")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/new")
    public ResponseEntity<Ticket> createTicket(@RequestBody TicketDTO ticketDTO) {
        Ticket createdTicket = ticketService.createTicket(ticketDTO, LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTicket);
    }
}

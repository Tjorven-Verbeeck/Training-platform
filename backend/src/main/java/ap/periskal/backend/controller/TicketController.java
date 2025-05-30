package ap.periskal.backend.controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.CreateResponseDTO;
import ap.periskal.backend.dto.ResponseDTO;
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

    @GetMapping()
    public ResponseEntity<List<TicketDTO>> getAllTickets() {
        List<TicketDTO> tickets = ticketService.getAllTickets();
        return ResponseEntity.ok(tickets);
    }

    @PostMapping("/new")
    public ResponseEntity<Ticket> createTicket(@RequestBody TicketDTO ticketDTO) {
        Ticket createdTicket = ticketService.createTicket(ticketDTO, LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTicket);
    }

    @GetMapping("/personal")
    public ResponseEntity<List<TicketDTO>> getMyTicket(Principal principal) {
        List<TicketDTO> tickets = ticketService.getMyTicket(principal.getName());
        return ResponseEntity.ok(tickets);
    }

    @PutMapping
    public ResponseEntity<Ticket> solveTicket(@RequestBody TicketDTO ticketDTO) {
        Ticket ticket = ticketService.getTicket(ticketDTO.getId());
        Ticket updatedTicket = ticketService.changeState(ticket, ticketDTO.getState());
        return ResponseEntity.ok(updatedTicket);
    }

    @PostMapping("/{ticketId}/responses")
    public ResponseEntity<ResponseDTO> addResponse(@PathVariable Long ticketId,
            @RequestBody CreateResponseDTO dto) {
        return ResponseEntity.ok(ticketService.addResponseToTicket(ticketId, dto));
    }

    @GetMapping("/{ticketId}/responses")
    public ResponseEntity<List<ResponseDTO>> getResponses(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ticketService.getResponsesForTicket(ticketId));
    }

}

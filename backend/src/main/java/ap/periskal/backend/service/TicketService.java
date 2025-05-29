package ap.periskal.backend.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.TicketDTO;
import ap.periskal.backend.exception.notfound.UserNotFoundException;
import ap.periskal.backend.exception.validation.ticket.InvalidTicketDataException;
import ap.periskal.backend.model.Ticket;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.TicketRepository;
import ap.periskal.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public Ticket createTicket(TicketDTO ticketDTO, LocalDateTime creationDateTime) {
        if (ticketDTO.getTitle() == null || ticketDTO.getTitle().isBlank()) {
            throw new InvalidTicketDataException("Ticket title must not be empty");
        }

        User user = userRepository.findByUserId(ticketDTO.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + ticketDTO.getUserId()));

        Ticket ticket = Ticket.builder()
                .title(ticketDTO.getTitle())
                .description(ticketDTO.getDescription())
                .category(ticketDTO.getCategory())
                .priority(ticketDTO.getPriority())
                .creationDate(creationDateTime)
                .user(user)
                .build();

        return ticketRepository.save(ticket);
    }
}

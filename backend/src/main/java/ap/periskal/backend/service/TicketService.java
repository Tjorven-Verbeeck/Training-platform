package ap.periskal.backend.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.TicketDTO;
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
        User user = userRepository.findByUserId(ticketDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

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

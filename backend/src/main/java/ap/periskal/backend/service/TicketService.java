package ap.periskal.backend.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.TicketDTO;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.notfound.UserNotFoundException;
import ap.periskal.backend.exception.validation.ticket.InvalidTicketDataException;
import ap.periskal.backend.model.Ticket;
import ap.periskal.backend.model.TicketState;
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
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setUserId(ticketDTO.getUserId());
                    return userRepository.save(newUser);
                });

        Ticket ticket = Ticket.builder()
                .title(ticketDTO.getTitle())
                .description(ticketDTO.getDescription())
                .category(ticketDTO.getCategory())
                .creationDate(creationDateTime)
                .state(TicketState.NEW)
                .user(user)
                .build();

        return ticketRepository.save(ticket);
    }

    public List<TicketDTO> getAllTickets() {
        List<TicketDTO> tickets = ticketRepository.findAll()
                .stream()
                .map(this::convertToTicketDTO)
                .toList();
        if (tickets.isEmpty()) {
            String message = "No tickets found.";
            log.error(message);
            return new ArrayList<>();
        }
        return tickets;
    }

    public List<TicketDTO> getMyTicket(String userId) {

        List<TicketDTO> myTickets = ticketRepository.findByUserUserId(userId).stream()
                .map(this::convertToTicketDTO)
                .toList();

        return myTickets;
    }

    public Ticket getTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> {
                    String message = "Cannot find ticket with id: " + id;
                    log.error(message);
                    return new TrainingNotFoundException(message);
                });
    }

    public Ticket changeState(Ticket ticket, TicketState state) {
        ticket.setState(state);
        return ticketRepository.save(ticket);
    }

    private TicketDTO convertToTicketDTO(Ticket ticket) {
        return new TicketDTO(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getCreationDate(),
                ticket.getState(),
                ticket.getUser().getUserId());
    }
}

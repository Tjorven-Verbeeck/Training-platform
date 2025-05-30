package ap.periskal.backend.service;

import ap.periskal.backend.dto.CreateResponseDTO;
import ap.periskal.backend.dto.ResponseDTO;
import ap.periskal.backend.dto.TicketDTO;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.validation.ticket.InvalidTicketDataException;
import ap.periskal.backend.model.Response;
import ap.periskal.backend.model.Ticket;
import ap.periskal.backend.model.TicketState;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.ResponseRepository;
import ap.periskal.backend.repository.TicketRepository;
import ap.periskal.backend.repository.UserRepository;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class TicketServiceTest {

    private TicketRepository ticketRepository;
    private UserRepository userRepository;
    private ResponseRepository responseRepository;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketRepository = mock(TicketRepository.class);
        userRepository = mock(UserRepository.class);
        responseRepository = mock(ResponseRepository.class);
        ticketService = new TicketService(ticketRepository, userRepository, responseRepository);
    }

    // Existing Tests
    @Test
    void givenValidTicket_whenCreateTicket_thenSaveAndReturnTicket() {
        TicketDTO dto = TicketDTO.builder()
                .title("Issue A")
                .description("Details")
                .category("Bug")
                .userId("PER00181")
                .build();

        User mockUser = new User();
        mockUser.setUserId("PER00181");

        when(userRepository.findByUserId("PER00181")).thenReturn(Optional.of(mockUser));

        LocalDateTime now = LocalDateTime.now();

        Ticket savedTicket = Ticket.builder()
                .id(1L)
                .title("Issue A")
                .description("Details")
                .category("Bug")
                .creationDate(now)
                .user(mockUser)
                .build();

        when(ticketRepository.save(any(Ticket.class))).thenReturn(savedTicket);

        Ticket result = ticketService.createTicket(dto, now);

        assertEquals("Issue A", result.getTitle());
        assertEquals("Bug", result.getCategory());
        assertEquals("Details", result.getDescription());
        assertEquals(mockUser, result.getUser());

        ArgumentCaptor<Ticket> ticketCaptor = ArgumentCaptor.forClass(Ticket.class);
        verify(ticketRepository).save(ticketCaptor.capture());
        Ticket captured = ticketCaptor.getValue();

        assertEquals("Issue A", captured.getTitle());
    }

    @Test
    void givenInvalidTitle_whenCreateTicket_thenThrowInvalidTicketDataException() {
        TicketDTO dto = TicketDTO.builder()
                .title(" ")
                .description("Missing title")
                .category("Bug")
                .userId("PER00181")
                .build();

        User mockUser = new User();
        mockUser.setUserId("PER00181");

        when(userRepository.findByUserId("PER00181")).thenReturn(Optional.of(mockUser));

        assertThrows(InvalidTicketDataException.class, () -> {
            ticketService.createTicket(dto, LocalDateTime.now());
        });
    }

    @Test
    void givenValidTickets_whenGetAllTickets_thenReturnTicketDTOList() {
        User mockUser = new User();
        mockUser.setUserId("PER00181");

        Ticket ticket = Ticket.builder()
                .id(1L)
                .title("Issue B")
                .description("Details about Issue B")
                .category("Bug")
                .creationDate(LocalDateTime.now())
                .user(mockUser)
                .build();

        List<Ticket> ticketList = List.of(ticket);
        when(ticketRepository.findAll()).thenReturn(ticketList);

        List<TicketDTO> result = ticketService.getAllTickets();

        assertEquals(1, result.size());
        TicketDTO dto = result.get(0);
        assertEquals("Issue B", dto.getTitle());
        assertEquals("Details about Issue B", dto.getDescription());
        assertEquals("Bug", dto.getCategory());
        assertEquals("PER00181", dto.getUserId());

        verify(ticketRepository).findAll();
    }

    @Test
    void givenValidTicketAndNewState_whenChangeState_thenUpdatesState() {
        Ticket ticket = Ticket.builder()
                .id(1L)
                .state(TicketState.NEW)
                .build();

        Ticket expected = Ticket.builder()
                .id(1L)
                .state(TicketState.IN_PROGRESS)
                .build();

        when(ticketRepository.save(any(Ticket.class))).thenReturn(expected);

        Ticket result = ticketService.changeState(ticket, TicketState.IN_PROGRESS);

        assertNotNull(result);
        assertEquals(TicketState.IN_PROGRESS, result.getState());
        verify(ticketRepository).save(ticket);
    }

    // New Tests
    @Test
    void givenEmptyTicketList_whenGetAllTickets_thenReturnEmptyList() {
        when(ticketRepository.findAll()).thenReturn(new ArrayList<>());

        List<TicketDTO> result = ticketService.getAllTickets();

        assertTrue(result.isEmpty());
        verify(ticketRepository).findAll();
    }

    @Test
    void givenValidUserId_whenGetMyTicket_thenReturnTicketDTOList() {
        User mockUser = new User();
        mockUser.setUserId("PER00181");

        Ticket ticket = Ticket.builder()
                .id(1L)
                .title("My Issue")
                .description("My issue details")
                .category("Feature")
                .creationDate(LocalDateTime.now())
                .state(TicketState.NEW)
                .user(mockUser)
                .build();

        List<Ticket> ticketList = List.of(ticket);
        when(ticketRepository.findByUserUserId("PER00181")).thenReturn(ticketList);

        List<TicketDTO> result = ticketService.getMyTicket("PER00181");

        assertEquals(1, result.size());
        TicketDTO dto = result.get(0);
        assertEquals("My Issue", dto.getTitle());
        assertEquals("My issue details", dto.getDescription());
        assertEquals("Feature", dto.getCategory());
        assertEquals("PER00181", dto.getUserId());
        assertEquals(TicketState.NEW, dto.getState());

        verify(ticketRepository).findByUserUserId("PER00181");
    }

    @Test
    void givenNoTicketsForUser_whenGetMyTicket_thenReturnEmptyList() {
        when(ticketRepository.findByUserUserId("PER00181")).thenReturn(new ArrayList<>());

        List<TicketDTO> result = ticketService.getMyTicket("PER00181");

        assertTrue(result.isEmpty());
        verify(ticketRepository).findByUserUserId("PER00181");
    }

    @Test
    void givenValidTicketId_whenGetTicket_thenReturnTicket() {
        User mockUser = new User();
        mockUser.setUserId("PER00181");

        Ticket ticket = Ticket.builder()
                .id(1L)
                .title("Issue C")
                .description("Details of Issue C")
                .category("Bug")
                .creationDate(LocalDateTime.now())
                .state(TicketState.NEW)
                .user(mockUser)
                .build();

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        Ticket result = ticketService.getTicket(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Issue C", result.getTitle());
        assertEquals("Details of Issue C", result.getDescription());
        assertEquals("Bug", result.getCategory());
        assertEquals(mockUser, result.getUser());

        verify(ticketRepository).findById(1L);
    }

    @Test
    void givenInvalidTicketId_whenGetTicket_thenThrowTrainingNotFoundException() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.empty());

        TrainingNotFoundException exception = assertThrows(TrainingNotFoundException.class, () -> {
            ticketService.getTicket(1L);
        });

        assertEquals("Cannot find ticket with id: 1", exception.getMessage());
        verify(ticketRepository).findById(1L);
    }

    @Test
    void givenValidTicketIdAndResponseDTO_whenAddResponseToTicket_thenReturnResponseDTO() {
        User mockUser = new User();
        mockUser.setUserId("PER00181");

        Ticket ticket = Ticket.builder()
                .id(1L)
                .title("Issue D")
                .state(TicketState.NEW)
                .user(mockUser)
                .build();

        CreateResponseDTO createResponseDTO = CreateResponseDTO.builder()
                .message("Response to ticket")
                .senderUserId("PER00181")
                .build();

        Response savedResponse = Response.builder()
                .id(1L)
                .message("Response to ticket")
                .timestamp(LocalDateTime.now())
                .ticket(ticket)
                .sender(mockUser)
                .build();

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(userRepository.findByUserId("PER00181")).thenReturn(Optional.of(mockUser));
        when(responseRepository.save(any(Response.class))).thenReturn(savedResponse);

        ResponseDTO result = ticketService.addResponseToTicket(1L, createResponseDTO);

        assertNotNull(result);
        assertEquals("Response to ticket", result.getMessage());
        assertEquals("PER00181", result.getSenderUserId());

        ArgumentCaptor<Response> responseCaptor = ArgumentCaptor.forClass(Response.class);
        verify(responseRepository).save(responseCaptor.capture());
        Response captured = responseCaptor.getValue();

        assertEquals("Response to ticket", captured.getMessage());
        assertEquals(ticket, captured.getTicket());
        assertEquals(mockUser, captured.getSender());

        verify(ticketRepository).findById(1L);
        verify(userRepository).findByUserId("PER00181");
    }

    @Test
    void givenInvalidTicketId_whenAddResponseToTicket_thenThrowTrainingNotFoundException() {
        CreateResponseDTO createResponseDTO = CreateResponseDTO.builder()
                .message("Response to ticket")
                .senderUserId("PER00181")
                .build();

        when(ticketRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> {
            ticketService.addResponseToTicket(1L, createResponseDTO);
        });

        verify(ticketRepository).findById(1L);
        verify(userRepository, never()).findByUserId(anyString());
        verify(responseRepository, never()).save(any(Response.class));
    }

    @Test
    void givenValidTicketId_whenGetResponsesForTicket_thenReturnResponseDTOList() {
        User mockUser = new User();
        mockUser.setUserId("PER00181");

        Ticket ticket = Ticket.builder()
                .id(1L)
                .title("Issue E")
                .state(TicketState.NEW)
                .user(mockUser)
                .build();

        Response response = Response.builder()
                .id(1L)
                .message("First response")
                .timestamp(LocalDateTime.now())
                .ticket(ticket)
                .sender(mockUser)
                .build();

        List<Response> responseList = List.of(response);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(responseRepository.findByTicket(ticket)).thenReturn(responseList);

        List<ResponseDTO> result = ticketService.getResponsesForTicket(1L);

        assertEquals(1, result.size());
        ResponseDTO dto = result.get(0);
        assertEquals("First response", dto.getMessage());
        assertEquals("PER00181", dto.getSenderUserId());

        verify(ticketRepository).findById(1L);
        verify(responseRepository).findByTicket(ticket);
    }

    @Test
    void givenValidTicketIdWithNoResponses_whenGetResponsesForTicket_thenReturnEmptyList() {
        User mockUser = new User();
        mockUser.setUserId("PER00181");

        Ticket ticket = Ticket.builder()
                .id(1L)
                .title("Issue E")
                .state(TicketState.NEW)
                .user(mockUser)
                .build();

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(responseRepository.findByTicket(ticket)).thenReturn(new ArrayList<>());

        List<ResponseDTO> result = ticketService.getResponsesForTicket(1L);

        assertTrue(result.isEmpty());
        verify(ticketRepository).findById(1L);
        verify(responseRepository).findByTicket(ticket);
    }

    @Test
    void givenInvalidTicketId_whenGetResponsesForTicket_thenThrowTrainingNotFoundException() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> {
            ticketService.getResponsesForTicket(1L);
        });

        verify(ticketRepository).findById(1L);
        verify(responseRepository, never()).findByTicket(any(Ticket.class));
    }

    @Test
    void givenNullTicketDTOFields_whenCreateTicket_thenThrowInvalidTicketDataException() {
        TicketDTO dto = TicketDTO.builder()
                .title(null) // Null title
                .description("Details")
                .category("Bug")
                .userId("PER00181")
                .build();

        User mockUser = new User();
        mockUser.setUserId("PER00181");

        when(userRepository.findByUserId("PER00181")).thenReturn(Optional.of(mockUser));

        assertThrows(InvalidTicketDataException.class, () -> {
            ticketService.createTicket(dto, LocalDateTime.now());
        });
    }

    @Test
    void givenNewUser_whenCreateTicket_thenCreateNewUserAndSaveTicket() {
        TicketDTO dto = TicketDTO.builder()
                .title("New User Issue")
                .description("Details")
                .category("Feature")
                .userId("NEW001")
                .build();

        User newUser = new User();
        newUser.setUserId("NEW001");

        Ticket savedTicket = Ticket.builder()
                .id(1L)
                .title("New User Issue")
                .description("Details")
                .category("Feature")
                .creationDate(LocalDateTime.now())
                .state(TicketState.NEW)
                .user(newUser)
                .build();

        when(userRepository.findByUserId("NEW001")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(newUser);
        when(ticketRepository.save(any(Ticket.class))).thenReturn(savedTicket);

        Ticket result = ticketService.createTicket(dto, LocalDateTime.now());

        assertNotNull(result);
        assertEquals("New User Issue", result.getTitle());
        assertEquals("Feature", result.getCategory());
        assertEquals("Details", result.getDescription());
        assertEquals(newUser, result.getUser());

        verify(userRepository).findByUserId("NEW001");
        verify(userRepository).save(any(User.class));
        verify(ticketRepository).save(any(Ticket.class));
    }
}
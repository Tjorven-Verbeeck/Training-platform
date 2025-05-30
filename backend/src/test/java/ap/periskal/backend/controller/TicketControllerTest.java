package ap.periskal.backend.controller;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import ap.periskal.backend.dto.CreateResponseDTO;
import ap.periskal.backend.dto.ResponseDTO;
import ap.periskal.backend.dto.TicketDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.validation.ticket.InvalidTicketDataException;
import ap.periskal.backend.model.Ticket;
import ap.periskal.backend.model.TicketState;
import ap.periskal.backend.model.User;
import ap.periskal.backend.service.TicketService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

public class TicketControllerTest {

        private MockMvc mockMvc;
        private TicketService ticketService;
        private static final ObjectMapper objectMapper = new ObjectMapper();

        @BeforeEach
        void setUp() {
                ticketService = mock(TicketService.class);
                TicketController ticketController = new TicketController(ticketService);
                mockMvc = MockMvcBuilders.standaloneSetup(ticketController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .build();
        }

        // Existing Tests
        @Test
        void givenValidTicket_whenCreateTicket_thenReturnsCreated() throws Exception {
                TicketDTO dto = TicketDTO.builder()
                                .title("Issue B")
                                .description("Info")
                                .category("Question")
                                .userId("PER00181")
                                .build();

                User user = new User();
                user.setUserId("PER00181");

                Ticket ticket = Ticket.builder()
                                .id(2L)
                                .title(dto.getTitle())
                                .description(dto.getDescription())
                                .category(dto.getCategory())
                                .creationDate(LocalDateTime.now())
                                .user(user)
                                .build();

                Mockito.when(ticketService.createTicket(Mockito.any(), Mockito.any())).thenReturn(ticket);

                mockMvc.perform(post("/help/new")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.title").value("Issue B"));
        }

        @Test
        void givenValidTickets_whenGetAllTickets_thenReturnsTicketList() throws Exception {
                TicketDTO ticket1 = TicketDTO.builder()
                                .id(1L)
                                .title("Test Ticket 1")
                                .description("Test Description 1")
                                .category("Finance")
                                .creationDate(LocalDateTime.now())
                                .userId("PER00001")
                                .build();

                TicketDTO ticket2 = TicketDTO.builder()
                                .id(2L)
                                .title("Test Ticket 2")
                                .description("Test Description 2")
                                .category("Training")
                                .creationDate(LocalDateTime.now())
                                .userId("PER00002")
                                .build();

                Mockito.when(ticketService.getAllTickets()).thenReturn(List.of(ticket1, ticket2));

                mockMvc.perform(get("/help")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].title").value("Test Ticket 1"))
                                .andExpect(jsonPath("$[1].title").value("Test Ticket 2"))
                                .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        void givenValidTicketDTO_whenPutRequest_thenReturnsUpdatedTicket() throws Exception {
                TicketDTO dto = TicketDTO.builder()
                                .id(1L)
                                .state(TicketState.SOLVED)
                                .build();

                Ticket originalTicket = Ticket.builder()
                                .id(1L)
                                .state(TicketState.IN_PROGRESS)
                                .build();

                Ticket updatedTicket = Ticket.builder()
                                .id(1L)
                                .state(TicketState.SOLVED)
                                .build();

                Mockito.when(ticketService.getTicket(1L)).thenReturn(originalTicket);
                Mockito.when(ticketService.changeState(originalTicket, TicketState.SOLVED)).thenReturn(updatedTicket);

                mockMvc.perform(
                                put("/help")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.state").value("SOLVED"));
        }

        // New Tests
        @Test
        void givenInvalidTicketDTO_whenCreateTicket_thenReturnsBadRequest() throws Exception {
                TicketDTO dto = TicketDTO.builder()
                                .title("") // Invalid title
                                .description("Info")
                                .category("Question")
                                .userId("PER00181")
                                .build();

                Mockito.when(ticketService.createTicket(Mockito.any(), Mockito.any()))
                                .thenThrow(new InvalidTicketDataException("Ticket title must not be empty"));

                mockMvc.perform(post("/help/new")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.message").value("Ticket title must not be empty"));
        }

        @Test
        void givenEmptyTicketList_whenGetAllTickets_thenReturnsEmptyList() throws Exception {
                Mockito.when(ticketService.getAllTickets()).thenReturn(List.of());

                mockMvc.perform(get("/help")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void givenValidPrincipal_whenGetMyTicket_thenReturnsTicketList() throws Exception {
                Principal principal = mock(Principal.class);
                Mockito.when(principal.getName()).thenReturn("PER00181");

                TicketDTO ticket = TicketDTO.builder()
                                .id(1L)
                                .title("My Ticket")
                                .description("Personal ticket description")
                                .category("Bug")
                                .creationDate(LocalDateTime.now())
                                .userId("PER00181")
                                .state(TicketState.NEW)
                                .build();

                Mockito.when(ticketService.getMyTicket("PER00181")).thenReturn(List.of(ticket));

                mockMvc.perform(get("/help/personal")
                                .principal(principal)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].title").value("My Ticket"))
                                .andExpect(jsonPath("$[0].userId").value("PER00181"))
                                .andExpect(jsonPath("$.length()").value(1));
        }

        @Test
        void givenNoTicketsForUser_whenGetMyTicket_thenReturnsEmptyList() throws Exception {
                Principal principal = mock(Principal.class);
                Mockito.when(principal.getName()).thenReturn("PER00181");

                Mockito.when(ticketService.getMyTicket("PER00181")).thenReturn(List.of());

                mockMvc.perform(get("/help/personal")
                                .principal(principal)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void givenInvalidTicketId_whenSolveTicket_thenReturnsNotFound() throws Exception {
                TicketDTO dto = TicketDTO.builder()
                                .id(1L)
                                .state(TicketState.SOLVED)
                                .build();

                Mockito.when(ticketService.getTicket(1L))
                                .thenThrow(new TrainingNotFoundException("Cannot find ticket with id: 1"));

                mockMvc.perform(put("/help")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value("Cannot find ticket with id: 1"));
        }

        @Test
        void givenValidTicketId_whenGetResponses_thenReturnsResponseDTOList() throws Exception {
                ResponseDTO responseDTO = new ResponseDTO(
                                1L,
                                "First response",
                                "PER00181",
                                LocalDateTime.now());

                Mockito.when(ticketService.getResponsesForTicket(1L)).thenReturn(List.of(responseDTO));

                mockMvc.perform(get("/help/1/responses")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].message").value("First response"))
                                .andExpect(jsonPath("$[0].senderUserId").value("PER00181"))
                                .andExpect(jsonPath("$.length()").value(1));
        }

        @Test
        void givenValidTicketIdWithNoResponses_whenGetResponses_thenReturnsEmptyList() throws Exception {
                Mockito.when(ticketService.getResponsesForTicket(1L)).thenReturn(List.of());

                mockMvc.perform(get("/help/1/responses")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void givenInvalidTicketId_whenGetResponses_thenReturnsNotFound() throws Exception {
                Mockito.when(ticketService.getResponsesForTicket(1L))
                                .thenThrow(new TrainingNotFoundException("Cannot find ticket with id: 1"));

                mockMvc.perform(get("/help/1/responses")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value("Cannot find ticket with id: 1"));
        }
}
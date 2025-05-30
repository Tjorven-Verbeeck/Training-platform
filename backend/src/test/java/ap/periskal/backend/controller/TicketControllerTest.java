package ap.periskal.backend.controller;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import ap.periskal.backend.dto.TicketDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.model.Ticket;
import ap.periskal.backend.model.TicketState;
import ap.periskal.backend.model.User;
import ap.periskal.backend.service.TicketService;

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

}

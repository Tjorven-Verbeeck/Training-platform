package ap.periskal.backend.controller;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.http.MediaType;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import ap.periskal.backend.dto.TicketDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.model.Ticket;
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
        // Given
        TicketDTO dto = TicketDTO.builder()
                .title("Issue B")
                .description("Info")
                .category("Question")
                .priority("Low")
                .userId("PER00181")
                .build();

        User user = new User();
        user.setUserId("PER00181");

        Ticket ticket = Ticket.builder()
                .id(2L)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .priority(dto.getPriority())
                .creationDate(LocalDateTime.now())
                .user(user)
                .build();

        Mockito.when(ticketService.createTicket(Mockito.any(), Mockito.any())).thenReturn(ticket);

        // When/Then
        mockMvc.perform(post("/help/new")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Issue B"))
                .andExpect(jsonPath("$.priority").value("Low"));
    }
}

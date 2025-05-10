package ap.periskal.backend.controller;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.Principal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import ap.periskal.backend.dto.ProgressDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
import ap.periskal.backend.service.ProgressService;

public class ProgressControllerTest {
    private MockMvc mockMvc;
    private ProgressService progressService;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {
        progressService = mock(ProgressService.class);
        ProgressController progressController = new ProgressController(progressService);
        mockMvc = MockMvcBuilders.standaloneSetup(progressController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // region PUT tests

    @Test
    void givenValidInputAndPrincipal_whenUpdateProgress_thenReturnsOk() throws Exception {
        ProgressDTO dto = new ProgressDTO(1L, true);

        Principal mockPrincipal = () -> "test-user";

        mockMvc.perform(post("/progress/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto))
                .principal(mockPrincipal))
                .andExpect(status().isOk());

        verify(progressService).updateProgress("test-user", 1L, true);
    }

    @Test
    void givenComponentNotFound_whenUpdateProgress_thenReturnsNotFound() throws Exception {
        ProgressDTO dto = new ProgressDTO(999L, true);
        Principal mockPrincipal = () -> "test-user";

        doThrow(new ComponentNotFoundException("Component not found"))
                .when(progressService).updateProgress("test-user", 999L, true);

        mockMvc.perform(post("/progress/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto))
                .principal(mockPrincipal))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Component not found"))
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    void givenNoPrincipal_whenUpdateProgress_thenReturnsUnauthorized() throws Exception {
        ProgressDTO dto = new ProgressDTO(1L, true);

        mockMvc.perform(post("/progress/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }

    // endregion

}

package ap.periskal.backend.controller;

import ap.periskal.backend.dto.ExamDTO;
import ap.periskal.backend.dto.ExamGenerationRequestDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.service.ExamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class ExamControllerTest {

    private MockMvc mockMvc;
    private ExamService examService;

    @BeforeEach
    public void setUp() {
        examService = Mockito.mock(ExamService.class);
        ExamController examController = new ExamController(examService);
        mockMvc = MockMvcBuilders
            .standaloneSetup(examController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    // region POST tests

    @Test
    void givenValidRequest_whenGenerateExam_thenReturnsExam() throws Exception {
        ExamGenerationRequestDTO request = new ExamGenerationRequestDTO();
        request.setTrainingId(1L);
        request.setUserId("user1");

        ExamDTO mockExamDTO = new ExamDTO();
        mockExamDTO.setId(1L);
        mockExamDTO.setTrainingId(1L);
        mockExamDTO.setUserId(1L);
        mockExamDTO.setExamDuration(1L);
        mockExamDTO.setMinimumScore(1L);
        mockExamDTO.setExamActive(true);

        when(examService.generateExam(any(Long.class), any(String.class))).thenReturn(mockExamDTO);

        Principal mockPrincipal = () -> "test-user";

        ResultActions result = mockMvc.perform(post("/exam/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainingId\":1,\"userId\":\"user1\"}")
                        .principal(mockPrincipal));

        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.trainingId").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.examDuration").value(1))
                .andExpect(jsonPath("$.minimumScore").value(1))
                .andExpect(jsonPath("$.examActive").value(true));

        verify(examService).generateExam(1L, "user1");
    }

    // endregion

}

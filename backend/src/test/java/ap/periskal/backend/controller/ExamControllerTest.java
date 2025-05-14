package ap.periskal.backend.controller;

import ap.periskal.backend.dto.ExamDTO;
import ap.periskal.backend.dto.ExamGenerationRequestDTO;
import ap.periskal.backend.dto.ExamResultDTO;
import ap.periskal.backend.dto.SubmittedExamDTO;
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
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
                mockExamDTO.setUserId("per1");
                mockExamDTO.setExamDuration(1L);
                mockExamDTO.setMinimumScore(1L);
                mockExamDTO.setExamActive(true);

                when(examService.generateExam(any(Long.class), any(String.class))).thenReturn(mockExamDTO);

                Principal mockPrincipal = () -> "test-user";

                ResultActions result = mockMvc.perform(post("/exam")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"trainingId\":1,\"userId\":\"user1\"}")
                                .principal(mockPrincipal));

                result.andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.trainingId").value(1))
                                .andExpect(jsonPath("$.userId").value("per1"))
                                .andExpect(jsonPath("$.examDuration").value(1))
                                .andExpect(jsonPath("$.minimumScore").value(1))
                                .andExpect(jsonPath("$.examActive").value(true));

                verify(examService).generateExam(1L, "user1");
        }

        @Test
        void givenValidSubmittedExam_whenSubmitExam_thenReturnsExamResult() throws Exception {
                Map<Long, List<Long>> mockAnswers = new HashMap<>();
                mockAnswers.put(1L, List.of(1L, 2L));
                mockAnswers.put(2L, List.of(3L, 4L));

                SubmittedExamDTO submittedExam = SubmittedExamDTO.builder()
                                .examId(1L)
                                .userId("per1")
                                .submittedAt(LocalDateTime.now())
                                .answers(mockAnswers)
                                .build();

                ExamResultDTO mockExamResultDTO = new ExamResultDTO();
                mockExamResultDTO.setScore(85);
                mockExamResultDTO.setPassed(true);

                when(examService.evaluateAndSaveResult(any(SubmittedExamDTO.class))).thenReturn(mockExamResultDTO);

                Principal mockPrincipal = () -> "test-user";

                String submittedExamJson = "{"
                                + "\"examId\": 1,"
                                + "\"userId\": \"per1\","
                                + "\"submittedAt\": \"2025-05-12T15:30:00\","
                                + "\"answers\": {"
                                + "\"1\": [1, 2],"
                                + "\"2\": [3, 4]"
                                + "}"
                                + "}";

                ResultActions result = mockMvc.perform(post("/exam/grade")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(submittedExamJson)
                                .principal(mockPrincipal));

                result.andExpect(status().isOk())
                                .andExpect(jsonPath("$.score").value(85))
                                .andExpect(jsonPath("$.passed").value(true));

                verify(examService).evaluateAndSaveResult(any(SubmittedExamDTO.class));
        }

        @Test
        void givenSubmissionWithEmptyQuestions_whenSubmitExam_thenReturnZeroScore() throws Exception {
                ExamResultDTO mockResult = new ExamResultDTO();
                mockResult.setScore(0);
                mockResult.setPassed(false);

                when(examService.evaluateAndSaveResult(any())).thenReturn(mockResult);

                String submission = "{"
                                + "\"examId\":1,"
                                + "\"userId\":1,"
                                + "\"answers\":{}"
                                + "}";

                mockMvc.perform(post("/exam/grade")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(submission)
                                .principal(() -> "user1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.score").value(0))
                                .andExpect(jsonPath("$.passed").value(false));
        }

        // endregion

}

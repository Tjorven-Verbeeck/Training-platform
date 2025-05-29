package ap.periskal.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import ap.periskal.backend.dto.FaqDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.service.FaqService;

class FaqControllerTest {

    private MockMvc mockMvc;
    private FaqService faqService;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        faqService = mock(FaqService.class);
        FaqController faqController = new FaqController(faqService);
        mockMvc = MockMvcBuilders.standaloneSetup(faqController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void givenValidFaq_whenCreateFaq_thenReturnsCreatedFaq() throws Exception {
        FaqDTO inputDto = new FaqDTO();
        inputDto.setFaqEnglish("Test question");
        inputDto.setAnswerEnglish("Test answer");

        FaqDTO outputDto = new FaqDTO();
        outputDto.setId(1L);
        outputDto.setFaqEnglish("Test question");
        outputDto.setAnswerEnglish("Test answer");

        when(faqService.createFaq(any(FaqDTO.class))).thenReturn(outputDto);

        ResultActions result = mockMvc.perform(post("/faq")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(inputDto)));

        result.andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.faqEnglish").value("Test question"))
            .andExpect(jsonPath("$.answerEnglish").value("Test answer"));
    
        verify(faqService).createFaq(any(FaqDTO.class));
    }
}

package ap.periskal.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;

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

    @Test
    void givenNoFaqsExist_whenGetAllFaqs_thenReturnEmptyList() throws Exception {
        when(faqService.getAllFaqs()).thenReturn(List.of());
    
        mockMvc.perform(get("/faq"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$").isArray())
           .andExpect(jsonPath("$").isEmpty());
    
        verify(faqService).getAllFaqs();
    }

    @Test
    void givenValidId_whenDeleteFaq_thenReturnOk() throws Exception {
        doNothing().when(faqService).deleteFaq(1L);
    
        mockMvc.perform(delete("/faq/1"))
           .andExpect(status().isOk());
    
        verify(faqService).deleteFaq(1L);
    }

    @Test
    void givenValidIdAndFaq_whenUpdateFaq_thenReturnUpdatedFaq() throws Exception {
        FaqDTO inputDto = new FaqDTO();
        inputDto.setFaqEnglish("Updated question");
    
        FaqDTO outputDto = new FaqDTO();
        outputDto.setId(1L);
        outputDto.setFaqEnglish("Updated question");
    
        when(faqService.updateFaq(eq(1L), any(FaqDTO.class))).thenReturn(outputDto);
    
        mockMvc.perform(put("/faq/1")
           .contentType(MediaType.APPLICATION_JSON)
           .content(objectMapper.writeValueAsString(inputDto)))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.id").value(1L))
           .andExpect(jsonPath("$.faqEnglish").value("Updated question"));
    
        verify(faqService).updateFaq(eq(1L), any(FaqDTO.class));
    }

    @Test
    void givenFaqsExist_whenGetAllFaqs_thenReturnFaqList() throws Exception {
        FaqDTO faq1 = new FaqDTO();
        faq1.setId(1L);
        faq1.setFaqEnglish("Question 1");
    
        FaqDTO faq2 = new FaqDTO();
        faq2.setId(2L);
        faq2.setFaqEnglish("Question 2");
    
        when(faqService.getAllFaqs()).thenReturn(List.of(faq1, faq2));
    
        mockMvc.perform(get("/faq"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[0].id").value(1L))
           .andExpect(jsonPath("$[0].faqEnglish").value("Question 1"))
           .andExpect(jsonPath("$[1].id").value(2L));
    
        verify(faqService).getAllFaqs();
    }

}

package ap.periskal.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.service.TrainingService;
import com.fasterxml.jackson.databind.ObjectMapper;

public class TrainingControllerTest {

    private MockMvc mockMvc;
    private TrainingService trainingService;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {
        trainingService = mock(TrainingService.class);
        TrainingController trainingController = new TrainingController(trainingService);
        mockMvc = MockMvcBuilders.standaloneSetup(trainingController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // Test GET /training - Success Case
    @Test
    void givenTrainingList_whenGetAllTraining_thenReturnStatusOkAndTrainingList() throws Exception {
        // Arrange
        TrainingBannerAdminDTO training1 = new TrainingBannerAdminDTO(1L, true, "Training 1 English",
                "Description of Training 1 in English", "Training 1 Nederlands",
                "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
                "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
                "Description de la formation 1 en français", "");
        TrainingBannerAdminDTO training2 = new TrainingBannerAdminDTO(2L, true, "Training 2 English",
                "Description of Training 2 in English", "Training 2 Nederlands",
                "Beschrijving van Training 2 in het Nederlands", "Training 2 Deutsch",
                "Beschreibung von Training 2 auf Deutsch", "Formation 2 Français",
                "Description de la formation 2 en français", "");
        List<TrainingBannerAdminDTO> trainings = Arrays.asList(training1, training2);
        when(trainingService.getAllTraining()).thenReturn(trainings);

        // Act
        ResultActions result = mockMvc.perform(get("/training"));

        // Assert
        result.andExpect(status().isOk())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$[0].id").value(1))
              .andExpect(jsonPath("$[0].nameEnglish").value("Training 1 English"))
              .andExpect(jsonPath("$[1].id").value(2))
              .andExpect(jsonPath("$[1].nameEnglish").value("Training 2 English"));
        verify(trainingService).getAllTraining();
    }

    // Test GET /training - Not Found Case
    @Test
    void givenNoTrainings_whenGetAllTraining_thenReturnStatusNotFound() throws Exception {
        // Arrange
        when(trainingService.getAllTraining()).thenThrow(new TrainingNotFoundException("No trainings found."));

        // Act
        ResultActions result = mockMvc.perform(get("/training"));

        // Assert
        result.andExpect(status().isNotFound());
        verify(trainingService).getAllTraining();
    }

    // Test GET /training/{id} - Success Case
    @Test
    void givenValidId_whenGetTraining_thenReturnStatusOkAndTraining() throws Exception {
        // Arrange
        long id = 1L;
        TrainingBannerAdminDTO training = new TrainingBannerAdminDTO(id, true, "Training 1 English",
                "Description of Training 1 in English", "Training 1 Nederlands",
                "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
                "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
                "Description de la formation 1 en français", "");
        when(trainingService.getTraining(id)).thenReturn(training);

        // Act
        ResultActions result = mockMvc.perform(get("/training/1"));

        // Assert
        result.andExpect(status().isOk())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$.id").value(1))
              .andExpect(jsonPath("$.nameEnglish").value("Training 1 English"));
        verify(trainingService).getTraining(id);
    }

    // Test GET /training/{id} - Not Found Case
    @Test
    void givenInvalidId_whenGetTraining_thenReturnStatusNotFound() throws Exception {
        // Arrange
        long id = 999L;
        when(trainingService.getTraining(id)).thenThrow(new TrainingNotFoundException("Cannot find training with id: " + id));

        // Act
        ResultActions result = mockMvc.perform(get("/training/999"));

        // Assert
        result.andExpect(status().isNotFound());
        verify(trainingService).getTraining(id);
    }

    // Test POST /training - Success Case without File
    @Test
    void givenValidTrainingWithoutFile_whenCreateTraining_thenReturnStatusCreated() throws Exception {
        // Arrange
        TrainingDTO inputTraining = new TrainingDTO(null, false, "New Training", "Description of new training", "", null, null, null, null, null, null, null);
        TrainingDTO savedTraining = new TrainingDTO(1L, false, "New Training", "Description of new training", "", null, null, null, null, null, null, null);
        when(trainingService.createTraining(any(TrainingDTO.class), isNull())).thenReturn(savedTraining);

        MockMultipartFile trainingPart = new MockMultipartFile("training", "", "application/json", objectMapper.writeValueAsString(inputTraining).getBytes());

        // Act
        ResultActions result = mockMvc.perform(multipart("/training")
                .file(trainingPart)
                .contentType(MediaType.MULTIPART_FORM_DATA));

        // Assert
        result.andExpect(status().isCreated())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$.id").value(1))
              .andExpect(jsonPath("$.nameEnglish").value("New Training"));
        verify(trainingService).createTraining(any(TrainingDTO.class), isNull());
    }

    // Test POST /training - Success Case with File
    @Test
    void givenValidTrainingWithFile_whenCreateTraining_thenReturnStatusCreated() throws Exception {
        // Arrange
        TrainingDTO inputTraining = new TrainingDTO(null, false, "New Training", "Description of new training", "", null, null, null, null, null, null, null);
        TrainingDTO savedTraining = new TrainingDTO(1L, false, "New Training", "Description of new training", "", null, null, null, null, null, null, null);
        MockMultipartFile imageFile = new MockMultipartFile("imageFile", "image.jpg", "image/jpeg", "fake image content".getBytes());
        when(trainingService.createTraining(any(TrainingDTO.class), any(MultipartFile.class))).thenReturn(savedTraining);

        MockMultipartFile trainingPart = new MockMultipartFile("training", "", "application/json", objectMapper.writeValueAsString(inputTraining).getBytes());

        // Act
        ResultActions result = mockMvc.perform(multipart("/training")
                .file(trainingPart)
                .file(imageFile)
                .contentType(MediaType.MULTIPART_FORM_DATA));

        // Assert
        result.andExpect(status().isCreated())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$.id").value(1))
              .andExpect(jsonPath("$.nameEnglish").value("New Training"));
        verify(trainingService).createTraining(any(TrainingDTO.class), any(MultipartFile.class));
    }

    // Test PUT /training/{id} - Success Case without File
    @Test
    void givenValidTraining_whenUpdateTraining_thenReturnStatusOk() throws Exception {
        // Arrange
        Long id = 1L;
        TrainingDTO inputTraining = new TrainingDTO(id, false, "Updated Training", "Updated Description", "", null, null, null, null, null, null, null);
        TrainingDTO updatedTraining = new TrainingDTO(id, false, "Updated Training", "Updated Description", "", null, null, null, null, null, null, null);
        when(trainingService.updateTraining(eq(id), any(TrainingDTO.class), isNull())).thenReturn(updatedTraining);

        MockMultipartFile trainingPart = new MockMultipartFile("training", "", "application/json", objectMapper.writeValueAsString(inputTraining).getBytes());

        // Act
        ResultActions result = mockMvc.perform(multipart(HttpMethod.PUT, "/training/1")
                .file(trainingPart)
                .contentType(MediaType.MULTIPART_FORM_DATA));

        // Assert
        result.andExpect(status().isOk())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$.id").value(1))
              .andExpect(jsonPath("$.nameEnglish").value("Updated Training"));
        verify(trainingService).updateTraining(eq(id), any(TrainingDTO.class), isNull());
    }

    // Test GET /training/active - Success Case
    @Test
    void givenActiveTraining_whenGetActiveTrainingForUser_thenReturnStatusOkAndActiveTrainingList() throws Exception {
        // Arrange
        TrainingBannerDTO training1 = new TrainingBannerDTO(1L, true, "Training 1 English", "Description of Training 1 in English", "");
        TrainingBannerDTO training2 = new TrainingBannerDTO(2L, true, "Training 2 English", "Description of Training 2 in English", "");
        List<TrainingBannerDTO> activeTrainings = Arrays.asList(training1, training2);
        when(trainingService.getActiveTrainingForUser("en")).thenReturn(activeTrainings);

        // Act
        ResultActions result = mockMvc.perform(get("/training/active")
                .header("Accept-Language", "en"));

        // Assert
        result.andExpect(status().isOk())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$[0].id").value(1))
              .andExpect(jsonPath("$[0].name").value("Training 1 English"))
              .andExpect(jsonPath("$[1].id").value(2))
              .andExpect(jsonPath("$[1].name").value("Training 2 English"));
        verify(trainingService).getActiveTrainingForUser("en");
    }

    // Test GET /training/active - Not Found Case
    @Test
    void givenNoActiveTrainings_whenGetActiveTrainingForUser_thenReturnStatusNotFound() throws Exception {
        // Arrange
        when(trainingService.getActiveTrainingForUser("en")).thenThrow(new TrainingNotFoundException("No active trainings found."));

        // Act
        ResultActions result = mockMvc.perform(get("/training/active")
                .header("Accept-Language", "en"));

        // Assert
        result.andExpect(status().isNotFound());
        verify(trainingService).getActiveTrainingForUser("en");
    }
}
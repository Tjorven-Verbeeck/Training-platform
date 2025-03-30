package ap.periskal.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.validation.module.InvalidModuleDataException;
import ap.periskal.backend.service.ModuleService;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ModuleControllerTest {

    private MockMvc mockMvc;
    private ModuleService moduleService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {
        moduleService = mock(ModuleService.class);
        ModuleController moduleController = new ModuleController(moduleService);
        mockMvc = MockMvcBuilders.standaloneSetup(moduleController)
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
    }

    // Test GET /module/all/{id} - Success Case
    @Test
    void givenTrainingId_whenGetModulesForTraining_thenReturnStatusOkAndModulesList() throws Exception {
        // Arrange
        ModuleDTO module1 = ModuleDTO.builder()
                .id(1L)
                .nameEnglish("Module 1")
                .descriptionEnglish("Description 1")
                .trainingID(1L)
                .active(false)
                .build();
        ModuleDTO module2 = ModuleDTO.builder()
                .id(2L)
                .nameEnglish("Module 2")
                .descriptionEnglish("Description 2")
                .trainingID(1L)
                .active(false)
                .build();
        List<ModuleDTO> modules = Arrays.asList(module1, module2);
        when(moduleService.getModulesForTraining(1L)).thenReturn(modules);

        // Act
        ResultActions result = mockMvc.perform(get("/module/all/1"));

        // Assert
        result.andExpect(status().isOk())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$[0].id").value(1))
              .andExpect(jsonPath("$[0].nameEnglish").value("Module 1"))
              .andExpect(jsonPath("$[1].id").value(2))
              .andExpect(jsonPath("$[1].nameEnglish").value("Module 2"));
        verify(moduleService).getModulesForTraining(1L);
    }

    // Test GET /module/all/{id} - Not Found Case
    @Test
    void givenTrainingId_whenNoModulesFound_thenReturnStatusNotFound() throws Exception {
        // Arrange
        when(moduleService.getModulesForTraining(1L))
                .thenThrow(new ModuleNotFoundException("No modules found for training ID: 1"));

        // Act
        ResultActions result = mockMvc.perform(get("/module/all/1"));

        // Assert
        result.andExpect(status().isNotFound());
        verify(moduleService).getModulesForTraining(1L);
    }

    // Test GET /module/{id} - Success Case
    @Test
    void givenModuleId_whenGetModule_thenReturnStatusOkAndModule() throws Exception {
        // Arrange
        ModuleDTO module = ModuleDTO.builder()
                .id(1L)
                .nameEnglish("Module 1")
                .descriptionEnglish("Description 1")
                .trainingID(1L)
                .active(false)
                .build();
        when(moduleService.getModuleDTO(1L)).thenReturn(module);

        // Act
        ResultActions result = mockMvc.perform(get("/module/1"));

        // Assert
        result.andExpect(status().isOk())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$.id").value(1))
              .andExpect(jsonPath("$.nameEnglish").value("Module 1"));
        verify(moduleService).getModuleDTO(1L);
    }

    // Test GET /module/{id} - Not Found Case
    @Test
    void givenInvalidModuleId_whenGetModule_thenReturnStatusNotFound() throws Exception {
        // Arrange
        when(moduleService.getModuleDTO(1L))
                .thenThrow(new ModuleNotFoundException("Module not found with ID: 1"));

        // Act
        ResultActions result = mockMvc.perform(get("/module/1"));

        // Assert
        result.andExpect(status().isNotFound());
        verify(moduleService).getModuleDTO(1L);
    }

    // Test POST /module - Success Case
    @Test
    void givenValidModule_whenCreateModule_thenReturnStatusCreated() throws Exception {
        // Arrange
        ModuleDTO inputModule = ModuleDTO.builder()
                .nameEnglish("New Module")
                .descriptionEnglish("New Description")
                .trainingID(1L)
                .active(false)
                .build();
        ModuleDTO createdModule = ModuleDTO.builder()
                .id(1L)
                .nameEnglish("New Module")
                .descriptionEnglish("New Description")
                .trainingID(1L)
                .active(false)
                .build();
        when(moduleService.createModule(any(ModuleDTO.class))).thenReturn(createdModule);

        // Act
        ResultActions result = mockMvc.perform(post("/module")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputModule)));

        // Assert
        result.andExpect(status().isCreated())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$.id").value(1))
              .andExpect(jsonPath("$.nameEnglish").value("New Module"));
        verify(moduleService).createModule(any(ModuleDTO.class));
    }

    // Test POST /module - Invalid Data Case
    @Test
    void givenInvalidModule_whenCreateModule_thenReturnStatusBadRequest() throws Exception {
        // Arrange
        ModuleDTO invalidModule = ModuleDTO.builder()
                .descriptionEnglish("Description")
                .trainingID(1L)
                .build(); // Missing nameEnglish
        when(moduleService.createModule(any(ModuleDTO.class)))
                .thenThrow(new InvalidModuleDataException("English module name cannot be empty"));

        // Act
        ResultActions result = mockMvc.perform(post("/module")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidModule)));

        // Assert
        result.andExpect(status().isBadRequest());
        verify(moduleService).createModule(any(ModuleDTO.class));
    }

    // Test POST /module - Training Not Found Case
    @Test
    void givenInvalidTrainingId_whenCreateModule_thenReturnStatusNotFound() throws Exception {
        // Arrange
        ModuleDTO module = ModuleDTO.builder()
                .nameEnglish("New Module")
                .descriptionEnglish("Description")
                .trainingID(999L)
                .build();
        when(moduleService.createModule(any(ModuleDTO.class)))
                .thenThrow(new TrainingNotFoundException("Training not found with ID: 999"));

        // Act
        ResultActions result = mockMvc.perform(post("/module")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(module)));

        // Assert
        result.andExpect(status().isNotFound());
        verify(moduleService).createModule(any(ModuleDTO.class));
    }

    // Test PUT /module - Success Case
    @Test
    void givenValidModule_whenUpdateModule_thenReturnStatusOk() throws Exception {
        // Arrange
        ModuleDTO inputModule = ModuleDTO.builder()
                .id(1L)
                .nameEnglish("Updated Module")
                .descriptionEnglish("Updated Description")
                .trainingID(1L)
                .active(true)
                .build();
        ModuleDTO updatedModule = ModuleDTO.builder()
                .id(1L)
                .nameEnglish("Updated Module")
                .descriptionEnglish("Updated Description")
                .trainingID(1L)
                .active(true)
                .build();
        when(moduleService.updateModule(any(ModuleDTO.class))).thenReturn(updatedModule);

        // Act
        ResultActions result = mockMvc.perform(put("/module")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputModule)));

        // Assert
        result.andExpect(status().isOk())
              .andExpect(content().contentType(MediaType.APPLICATION_JSON))
              .andExpect(jsonPath("$.id").value(1))
              .andExpect(jsonPath("$.nameEnglish").value("Updated Module"));
        verify(moduleService).updateModule(any(ModuleDTO.class));
    }

    // Test PUT /module - Not Found Case
    @Test
    void givenInvalidModuleId_whenUpdateModule_thenReturnStatusNotFound() throws Exception {
        // Arrange
        ModuleDTO module = ModuleDTO.builder()
                .id(999L)
                .nameEnglish("Updated Module")
                .descriptionEnglish("Description")
                .trainingID(1L)
                .build();
        when(moduleService.updateModule(any(ModuleDTO.class)))
                .thenThrow(new ModuleNotFoundException("Module not found with ID: 999"));

        // Act
        ResultActions result = mockMvc.perform(put("/module")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(module)));

        // Assert
        result.andExpect(status().isNotFound());
        verify(moduleService).updateModule(any(ModuleDTO.class));
    }

    // Test PUT /module - Invalid Data Case
    @Test
    void givenInvalidModuleData_whenUpdateModule_thenReturnStatusBadRequest() throws Exception {
        // Arrange
        ModuleDTO invalidModule = ModuleDTO.builder()
                .id(1L)
                .descriptionEnglish("Description")
                .trainingID(1L)
                .build(); // Missing nameEnglish
        when(moduleService.updateModule(any(ModuleDTO.class)))
                .thenThrow(new InvalidModuleDataException("English module name cannot be empty"));

        // Act
        ResultActions result = mockMvc.perform(put("/module")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidModule)));

        // Assert
        result.andExpect(status().isBadRequest());
        verify(moduleService).updateModule(any(ModuleDTO.class));
    }
}
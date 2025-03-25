package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.service.ModuleService;

public class ModuleControllerTest {

    private ModuleController moduleController;
    private ModuleService moduleService;

    @BeforeEach
    public void setUp() {
        moduleService = Mockito.mock(ModuleService.class);
        moduleController = new ModuleController(moduleService);
    }

    @Test
    void givenTrainingId_whenGetModulesForTraining_thenReturnStatusOkAndModulesList() {
        ModuleDTO module1 = ModuleDTO.builder()
                .id(1L)
                .active(false)
                .nameEnglish("Module 1")
                .descriptionEnglish("Description of Module 1")
                .trainingID(0L)
                .build();
        ModuleDTO module2 = ModuleDTO.builder()
                .id(2L)
                .active(false)
                .nameEnglish("Module 2")
                .descriptionEnglish("Description of Module 2")
                .trainingID(0L)
                .build();
        List<ModuleDTO> expectedModules = Arrays.asList(module1, module2);

        when(moduleService.getModulesForTraining(0L)).thenReturn(expectedModules);

        ResponseEntity<List<ModuleDTO>> response = moduleController.getAllModuleForTraining(0L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedModules, response.getBody());
        verify(moduleService).getModulesForTraining(0L);
    }

    @Test
    void givenTrainingId_whenNoModulesFound_thenReturnStatusNotFound() {
        when(moduleService.getModulesForTraining(1L))
                .thenThrow(new IllegalArgumentException("No modules found for training ID: 1"));

        ResponseEntity<List<ModuleDTO>> response = moduleController.getAllModuleForTraining(1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(moduleService).getModulesForTraining(1L);
    }

    @Test
    void givenTrainingId_whenUnexpectedErrorOccurs_thenReturnStatusInternalServerError() {
        when(moduleService.getModulesForTraining(1L)).thenThrow(new RuntimeException("Unexpected error"));

        ResponseEntity<List<ModuleDTO>> response = moduleController.getAllModuleForTraining(1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(moduleService).getModulesForTraining(1L);
    }

    @Test
    void givenValidModule_whenCreateModule_thenReturnStatusCreated() throws Exception {
        ModuleDTO moduleDTO = ModuleDTO.builder()
                .nameEnglish("New Module")
                .descriptionEnglish("Description of new module")
                .trainingID(0L)
                .build();
        ModuleDTO createdModule = ModuleDTO.builder()
                .id(1L)
                .nameEnglish("New Module")
                .descriptionEnglish("Description of new module")
                .trainingID(0L)
                .active(false)
                .build();

        when(moduleService.createModule(moduleDTO)).thenReturn(createdModule);

        ResponseEntity<?> response = moduleController.createModule(moduleDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(createdModule, response.getBody());
        verify(moduleService).createModule(moduleDTO);
    }

    @Test
    void givenInvalidModule_whenCreateModule_thenReturnStatusBadRequest() throws Exception {
        ModuleDTO moduleDTO = ModuleDTO.builder().build();

        when(moduleService.createModule(any(ModuleDTO.class)))
                .thenThrow(new IllegalArgumentException("Invalid module data"));

        ResponseEntity<?> response = moduleController.createModule(moduleDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(moduleService).createModule(any(ModuleDTO.class));
    }

    @Test
    void givenValidModuleId_whenGetModule_thenReturnStatusOkAndModule() throws Exception {
        ModuleDTO expectedModule = ModuleDTO.builder()
                .id(1L)
                .nameEnglish("Module 1")
                .descriptionEnglish("Description of Module 1")
                .trainingID(0L)
                .active(false)
                .build();

        when(moduleService.getModuleDTO(1L)).thenReturn(expectedModule);

        ResponseEntity<ModuleDTO> response = moduleController.getModule(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedModule, response.getBody());
        verify(moduleService).getModuleDTO(1L);
    }

    @Test
    void givenInvalidModuleId_whenGetModule_thenReturnStatusInternalServerError() throws Exception {
        when(moduleService.getModuleDTO(999L)).thenThrow(new Exception("Module not found"));

        ResponseEntity<ModuleDTO> response = moduleController.getModule(999L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(moduleService).getModuleDTO(999L);
    }

    @Test
    void givenValidModuleId_whenUnexpectedErrorOccursInGetModule_thenReturnStatusInternalServerError()
            throws Exception {
        when(moduleService.getModuleDTO(1L)).thenThrow(new RuntimeException("Unexpected error"));

        ResponseEntity<ModuleDTO> response = moduleController.getModule(1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(moduleService).getModuleDTO(1L);
    }

    @Test
    void givenValidModule_whenUpdateModule_thenReturnStatusOk() throws Exception {
        ModuleDTO moduleDTO = ModuleDTO.builder()
                .id(1L)
                .nameEnglish("Updated Module")
                .descriptionEnglish("Updated description")
                .trainingID(0L)
                .active(true)
                .build();
        ModuleDTO updatedModule = ModuleDTO.builder()
                .id(1L)
                .nameEnglish("Updated Module")
                .descriptionEnglish("Updated description")
                .trainingID(0L)
                .active(true)
                .build();

        when(moduleService.updateModule(moduleDTO)).thenReturn(updatedModule);

        ResponseEntity<ModuleDTO> response = moduleController.updateModule(moduleDTO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(updatedModule, response.getBody());
        verify(moduleService).updateModule(moduleDTO);
    }

    @Test
    void givenInvalidModule_whenUpdateModule_thenReturnStatusBadRequest() throws Exception {
        ModuleDTO moduleDTO = ModuleDTO.builder().build();

        when(moduleService.updateModule(any(ModuleDTO.class)))
                .thenThrow(new IllegalArgumentException("Invalid module data"));

        ResponseEntity<ModuleDTO> response = moduleController.updateModule(moduleDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(moduleService).updateModule(any(ModuleDTO.class));
    }

    @Test
    void givenValidModule_whenCreateModule_thenReturnStatusInternalServerError() throws Exception {
        ModuleDTO moduleDTO = ModuleDTO.builder()
                .nameEnglish("New Module")
                .descriptionEnglish("Description of new module")
                .trainingID(0L)
                .build();

        when(moduleService.createModule(moduleDTO)).thenThrow(new RuntimeException("Unexpected error"));

        ResponseEntity<?> response = moduleController.createModule(moduleDTO);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(Map.of("error", "An unexpected error occurred: Unexpected error"), response.getBody());
        verify(moduleService).createModule(moduleDTO);
    }

}

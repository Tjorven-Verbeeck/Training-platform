package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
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
        Training training = new Training("name", "descrtiption");
        long trainingId = 0L;
        Module module1 = new Module(1L, false, "Module 1", "Description of Module 1", training, null);
        Module module2 = new Module(2L, false, "Module 2", "Description of Module 2", training, null);
        List<Module> expectedModules = Arrays.asList(module1, module2);
        when(moduleService.getModulesForTraining(trainingId)).thenReturn(expectedModules);

        ResponseEntity<List<Module>> response = moduleController.getAllModuleForTraining(trainingId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedModules, response.getBody());
        verify(moduleService).getModulesForTraining(trainingId);
    }

    @Test
    void givenTrainingId_whenNoModulesFound_thenReturnStatusNotFound() {
        long trainingId = 1L;
        when(moduleService.getModulesForTraining(trainingId))
                .thenThrow(new IllegalArgumentException("No modules found for training ID: " + trainingId));

        ResponseEntity<List<Module>> response = moduleController.getAllModuleForTraining(trainingId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(moduleService).getModulesForTraining(trainingId);
    }

    @Test
    void givenTrainingId_whenUnexpectedErrorOccurs_thenReturnStatusInternalServerError() {
        long trainingId = 1L;
        when(moduleService.getModulesForTraining(trainingId)).thenThrow(new RuntimeException("Unexpected error"));

        ResponseEntity<List<Module>> response = moduleController.getAllModuleForTraining(trainingId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(moduleService).getModulesForTraining(trainingId);
    }
}

package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional // Ensures that the persistence context remains open for lazy initialization
public class ModuleServiceTest {

    private ModuleRepository moduleRepository;
    private TrainingRepository trainingRepository;
    private ModuleService moduleService;

    public ModuleServiceTest(ModuleRepository moduleRepository, TrainingRepository trainingRepository,
                             ModuleService moduleService) {
        this.moduleRepository = moduleRepository;
        this.trainingRepository = trainingRepository;
        this.moduleService = moduleService;
    }

    private Training training1;
    private Training training2;

    @BeforeEach
void setUp() {
    moduleRepository.deleteAll();
    trainingRepository.deleteAll();

    training1 = new Training(null, false, "Training 1", "Description for Training 1", "", null);
    training2 = new Training(null, false, "Training 2", "Description for Training 2", "", null);

    trainingRepository.save(training1);
    trainingRepository.save(training2);

    // Provide an empty list for components instead of null
    Module module1 = new Module(null, false, "Module 1", "Description of Module 1", training1, new ArrayList<>());
    Module module2 = new Module(null, false, "Module 2", "Description of Module 2", training1, new ArrayList<>());
    Module module3 = new Module(null, false, "Module 3", "Description of Module 3", training2, new ArrayList<>());

    moduleRepository.saveAll(Arrays.asList(module1, module2, module3));
}

    @Test
    void givenTrainingId_whenModulesFound_thenReturnModules() {
        long trainingId = training1.getId();

        List<ModuleDTO> modules = moduleService.getModulesForTraining(trainingId);

        assertNotNull(modules);
        assertEquals(2, modules.size());
        assertTrue(modules.stream().anyMatch(module -> module.getName().equals("Module 1")));
        assertTrue(modules.stream().anyMatch(module -> module.getName().equals("Module 2")));
    }

    @Test
    void givenTrainingId_whenNoModulesFound_thenThrowIllegalArgumentException() {
        long trainingId = -1L;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            moduleService.getModulesForTraining(trainingId);
        });

        assertEquals("No modules found for training ID: " + trainingId, exception.getMessage());
    }

    @Test
    void givenTrainingId_whenModulesAreMissing_thenReturnEmptyList() {
        long trainingId = training2.getId();

        List<ModuleDTO> modules = moduleService.getModulesForTraining(trainingId);

        assertNotNull(modules);
        assertEquals(1, modules.size());
        assertTrue(modules.stream().anyMatch(module -> module.getName().equals("Module 3")));
    }

    @Test
    void givenValidTrainingId_whenGetModules_thenReturnModules() {
        long trainingId = training1.getId();

        List<Module> modules = moduleRepository.findByTraining_id(trainingId);

        assertNotNull(modules);
        assertTrue(modules.size() > 0);
        assertTrue(modules.stream().anyMatch(module -> module.getName().equals("Module 1")));
    }

    @Test
    void givenInvalidTrainingId_whenGetModules_thenThrowIllegalArgumentException() {
        long invalidTrainingId = 999L;

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            moduleService.getModulesForTraining(invalidTrainingId);
        });

        assertEquals("No modules found for training ID: " + invalidTrainingId, ex.getMessage());
    }

    @Test
    void givenValidModule_whenCreateModule_thenReturnModule_service() throws Exception {
        ModuleDTO moduleDTO = ModuleDTO.builder()
                .active(false)
                .name("New Module")
                .description("New Module Description")
                .trainingID(training1.getId())
                .components(null)
                .build();

        ModuleDTO response = moduleService.createModule(moduleDTO);

        // Verify that the created module has been assigned an ID and the expected properties
        assertNotNull(response.getId());
        assertEquals("New Module", response.getName());
        assertEquals("New Module Description", response.getDescription());
        assertEquals(false, response.isActive());
    }

    @Test
    void givenInValidNameModule_whenCreateModule_thenThrowException() {
        ModuleDTO moduleDTO = ModuleDTO.builder()
                .active(false)
                .name("")
                .description("New Module Description")
                .trainingID(training1.getId())
                .components(null)
                .build();

        IllegalArgumentException response = assertThrows(IllegalArgumentException.class,
                () -> moduleService.createModule(moduleDTO));

        assertEquals("Module name cannot be empty", response.getMessage());
    }

    @Test
    void givenInValidDescriptionModule_whenCreateModule_thenThrowException() {
        ModuleDTO moduleDTO = ModuleDTO.builder()
                .active(false)
                .name("New Module")
                .description("")
                .trainingID(training1.getId())
                .components(null)
                .build();

        IllegalArgumentException response = assertThrows(IllegalArgumentException.class,
                () -> moduleService.createModule(moduleDTO));

        assertEquals("Module description cannot be empty", response.getMessage());
    }

    @Test
    void givenValidModuleId_whenGetModule_thenReturnModule() throws Exception {
        Module module = moduleRepository.findAll().get(1);
        ModuleDTO result = moduleService.getModuleDTO(module.getId());

        assertNotNull(result);
        assertEquals(module.getId(), result.getId());
        assertEquals(module.getName(), result.getName());
        assertEquals(module.getDescription(), result.getDescription());
    }

    @Test
    void givenInvalidModuleId_whenGetModule_thenThrowException() {
        Exception exception = assertThrows(Exception.class, () -> {
            moduleService.getModuleDTO(999L);
        });

        assertEquals("Module not found.", exception.getMessage());
    }
}

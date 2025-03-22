package ap.periskal.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL) // for constructor injection in tests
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

        Module module1 = new Module(0L, false, "Module 1", "Description of Module 1", training1, null);
        Module module2 = new Module(0L, false, "Module 2", "Description of Module 2", training1, null);
        Module module3 = new Module(0L, false, "Module 3", "Description of Module 3", training2, null);

        moduleRepository.saveAll(Arrays.asList(module1, module2, module3));
    }

    @Test
    void givenTrainingId_whenModulesFound_thenReturnModules() {
        long trainingId = training1.getId();

        List<Module> modules = moduleService.getModulesForTraining(trainingId);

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

        List<Module> modules = moduleService.getModulesForTraining(trainingId);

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

    // @Test
    // void givenValidModule_whenCreateModule_thenReturnModule_service() throws Exception {
    //     ModuleDTO moduleDTO = new ModuleDTO(null, false, "New Module", "New Module Description", training1.getId(), null);
    //     Module module = new Module(0L, false, "New Module", "New Module Description", training1, null);

    //     Module response = moduleService.saveModule(moduleDTO);

    //     assertEquals(module.getName(), response.getName());
    //     assertEquals(module.getDescription(), response.getDescription());
    //     assertEquals(module.getActive(), response.getActive());
    // }

    // @Test
    // void givenInValidNameModule_whenCreateModule_thenReturnModule_service() throws Exception {
    //     ModuleDTO moduleDTO = new ModuleDTO(null, false, "", "New Module Description", training1.getId(), null);

    //     IllegalArgumentException response = assertThrows(IllegalArgumentException.class,
    //             () -> moduleService.saveModule(moduleDTO));

    //     assertEquals("Module name cannot be empty", response.getMessage());
    // }

    // @Test
    // void givenInValidDescriptionModule_whenCreateModule_thenReturnModule_service() throws Exception {
    //     ModuleDTO moduleDTO = new ModuleDTO(null, false, "New Module", "", training1.getId(), null);

    //     IllegalArgumentException response = assertThrows(IllegalArgumentException.class,
    //             () -> moduleService.saveModule(moduleDTO));

    //     assertEquals("Module description cannot be empty", response.getMessage());
    // }

    // @Test
    // void givenValidModuleId_whenGetModule_thenReturnModule() throws Exception {

    //     Module id = moduleRepository.findAll().get(1);
    //     Module result = moduleService.getModule(id.getId());

    //     assertNotNull(result);
    //     assertEquals(id.getId(), result.getId());
    //     assertEquals(id.getName(), result.getName());
    //     assertEquals(id.getDescription(), result.getDescription());
    // }

    // @Test
    // void givenInvalidModuleId_whenGetModule_thenThrowException() {

    //     Exception exception = assertThrows(Exception.class, () -> {
    //         moduleService.getModule(999L);
    //     });

    //     assertEquals("Training not found.", exception.getMessage());
    // }

}

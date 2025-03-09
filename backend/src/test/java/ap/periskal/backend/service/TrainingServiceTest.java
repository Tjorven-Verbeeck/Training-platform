package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL) // for constructor injection in tests
public class TrainingServiceTest {

    private TrainingRepository trainingRepository;
    private TrainingService trainingService;
    private ModuleRepository moduleRepository;
    private MultipartFile mockFile;

    public TrainingServiceTest(TrainingRepository trainingRepository, TrainingService trainingService,
            ModuleRepository moduleRepository) {
        this.trainingRepository = trainingRepository;
        this.trainingService = trainingService;
        this.moduleRepository = moduleRepository;
    }

    @BeforeEach
    void setUp() {
        moduleRepository.deleteAll();
        trainingRepository.deleteAll();

        Training training1 = new Training(null, false, "Training 1", "beschrijving van training 1 van Periskal Academy",
                "", null);
        Training training2 = new Training(null, false, "Training 2", "beschrijving van training 2 van Periskal Academy",
                "", null);

        trainingRepository.save(training1);
        trainingRepository.save(training2);

        mockFile = Mockito.mock(MultipartFile.class);
    }

    @Test
    void givenPopulatedDatabase_whenGetAllTraining_thenReturnCorrectSizeAndName() {

        List<Training> trainings = trainingService.getAllTraining();

        assertEquals(trainings.size(), 2);
        assertEquals(trainings.get(0).getName(), "Training 1");
        assertEquals(trainings.get(1).getName(), "Training 2");

    }

    @Test
    void givenEmptyDatabase_whenGetAllTraining_thenReturnEmptyList() {

        trainingRepository.deleteAll();
        List<Training> trainings = trainingService.getAllTraining();

        assertTrue(trainings.isEmpty());
    }

    @Test
    void givenPopulatedDatabaseAndValidId_whenDeleteTraining_thenTrainingIsRemoved() {
        List<Training> trainings = trainingRepository.findAll();
        long id = trainings.get(0).getId();
        trainingService.deleteTraining(id);
        Optional<Training> deleted = trainingRepository.findById(id);
        assertTrue(deleted.isEmpty());
    }

    @Test
    void givenPopulatedDatabaseAndNegativeId_whenDeleteTraining_thenThrowIllegalArgumentException() {
        long id = -1;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            trainingService.deleteTraining(id);
        });
        assertEquals("invalid trainingId: " + id, ex.getMessage());
    }

    @Test
    void givenPopulatedDatabaseAndUnkownId_whenDeleteTraining_thenThrowIllegalArgumentException() {
        long id = 999;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            trainingService.deleteTraining(id);
        });
        assertEquals("cannot find training with id: " + id, ex.getMessage());
    }

    // @Test
    // void givenValidTrainingWithoutFile_whenCreateTraining_thenTrainingIsCreated()
    // throws Exception {
    // TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description
    // of new training", "", null);
    // Training training = new Training(0L, false, "New Training", "Description of
    // new training", "", null);

    // when(trainingService.createTraining(trainingDTO, null)).thenReturn(training);

    // Training result = trainingService.createTraining(trainingDTO, null);

    // assertNotNull(result.getId());
    // assertEquals("New Training", result.getName());
    // assertEquals("Description of new training", result.getDescription());
    // assertNull(result.getBannerPath());

    // verify(trainingRepository).save(any(Training.class));
    // }

    // @Test
    // void
    // givenValidTrainingWithFile_whenSaveTraining_thenTrainingAndBannerAreSaved()
    // throws Exception {
    // TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description
    // of new training",
    // "uploads/test-image.jpg", null);
    // Training training = new Training(0L, false, "New Training", "Description of
    // new training",
    // "uploads/test-image.jpg", null);

    // when(trainingService.createTraining(trainingDTO,
    // mockFile)).thenReturn(training);

    // Training result = trainingService.createTraining(trainingDTO, mockFile);

    // assertNotNull(result.getId());
    // assertEquals("New Training", result.getName());
    // assertEquals("Description of new training", result.getDescription());
    // assertNotNull(result.getBannerPath());
    // assertTrue(result.getBannerPath().contains("test-image.jpg"));

    // verify(trainingRepository).save(any(Training.class));

    // String absolutePath = result.getBannerPath();
    // Path filePath = Paths.get(absolutePath);
    // Files.deleteIfExists(filePath);
    // }

    @Test
    public void givenValidId_whenGetTraining_thenReturnTraining() {
        long id = trainingRepository.findAll().get(0).getId();
        Training result = trainingService.getTraining(id);
        assertEquals("Training 1", result.getName());

    }

    @Test
    void givenNegativeId_whenGetTraining_thenThrowIllegalArgumentException() {
        long id = -1;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            trainingService.getTraining(id);
        });
        assertEquals("invalid trainingId: " + id, ex.getMessage());
    }

    @Test
    void givenUnkownId_whenGetTraining_thenThrowIllegalArgumentException() {
        long id = 999;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            trainingService.getTraining(id);
        });
        assertEquals("cannot find training with id: " + id, ex.getMessage());
    }

    @Test
    void givenValidId_whenGetTrainingById_thenReturnTraining() {
        Training training = trainingRepository.findAll().get(0);
        long id = training.getId();
        Training result = trainingService.getTraining(id);
        assertEquals(training.getId(), result.getId());
        assertEquals(training.getName(), result.getName());
    }

}

package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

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
                "");
        Training training2 = new Training(null, false, "Training 2", "beschrijving van training 2 van Periskal Academy",
                "");

        trainingRepository.save(training1);
        trainingRepository.save(training2);

        mockFile = Mockito.mock(MultipartFile.class);
    }

    /*
     * @Test
     * void givenPopulatedDatabase_whenGetAllTraining_thenReturnCorrectSizeAndName()
     * {
     * 
     * List<Training> trainings = trainingService.getAllTraining();
     * 
     * assertEquals(trainings.size(), 2);
     * assertEquals(trainings.get(0).getName(), "Training 1");
     * assertEquals(trainings.get(1).getName(), "Training 2");
     * 
     * }
     * 
     * @Test
     * void givenEmptyDatabase_whenGetAllTraining_thenReturnEmptyList() {
     * 
     * trainingRepository.deleteAll();
     * List<Training> trainings = trainingService.getAllTraining();
     * 
     * assertTrue(trainings.isEmpty());
     * 
     * }
     */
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

    // Banner
    @Test
    void givenValidTrainingAndFile_whenSaveImage_thenImagePathIsSaved() throws Exception {
        Training training = trainingRepository.findAll().get(0);
        long trainingId = training.getId();

        when(mockFile.getOriginalFilename()).thenReturn("test-image.jpg");
        when(mockFile.getBytes()).thenReturn("dummy image content".getBytes());

        trainingService.saveImage(trainingId, mockFile);

        Training updatedTraining = trainingRepository.findById(trainingId).orElseThrow();

        assertNotNull(updatedTraining.getBannerPath());
        assertTrue(updatedTraining.getBannerPath().contains("test-image.jpg"));

        String absolutePath = "C:/projectSoftwarePhotos/uploads/" + updatedTraining.getBannerPath().substring(7);
        Path filePath = Paths.get(absolutePath);
        Files.deleteIfExists(filePath);
    }

    @Test
    void givenInvalidTrainingId_whenSaveImage_thenThrowException() throws Exception {

        long trainingId = 99;

        Exception exception = assertThrows(Exception.class, () -> {
            trainingService.saveImage(trainingId, mockFile);
        });

        assertEquals("Training with id " + trainingId + " was not found.", exception.getMessage());
    }

    @Test
    void givenInvalidFileType_whenSaveImage_thenThrowException() throws Exception {

        Training training = trainingRepository.findAll().get(0);
        long trainingId = training.getId();

        when(mockFile.getOriginalFilename()).thenReturn("test-document.pdf");

        Exception exception = assertThrows(Exception.class, () -> {
            trainingService.saveImage(trainingId, mockFile);
        });

        assertEquals("Invalid file type. Only image files are allowed.", exception.getMessage());
    }

    @Test
    void givenValidTrainingWithoutFile_whenSaveTraining_thenTrainingIsSaved() throws Exception {
        Training newTraining = new Training(null, false, "New Training", "Description of new training", null);

        Training savedTraining = trainingService.saveTraining(newTraining, null);

        assertNotNull(savedTraining.getId());
        assertEquals("New Training", savedTraining.getName());
        assertEquals("Description of new training", savedTraining.getDescription());
        assertNull(savedTraining.getBannerPath());

        Optional<Training> foundTraining = trainingRepository.findById(savedTraining.getId());
        assertTrue(foundTraining.isPresent());
    }

    @Test
    void givenValidTrainingWithFile_whenSaveTraining_thenTrainingAndBannerAreSaved() throws Exception {
        Training newTraining = new Training(null, false, "New Training", "Description of new training", "");

        when(mockFile.getOriginalFilename()).thenReturn("test-image.jpg");
        when(mockFile.getBytes()).thenReturn("dummy image content".getBytes());
        when(mockFile.isEmpty()).thenReturn(false);

        Training savedTraining = trainingService.saveTraining(newTraining, mockFile);

        assertNotNull(savedTraining.getId());
        assertEquals("New Training", savedTraining.getName());
        assertEquals("Description of new training", savedTraining.getDescription());
        assertNotNull(savedTraining.getBannerPath());
        assertTrue(savedTraining.getBannerPath().contains("test-image.jpg"));

        Optional<Training> foundTraining = trainingRepository.findById(savedTraining.getId());
        assertTrue(foundTraining.isPresent());

        String absolutePath = savedTraining.getBannerPath();
        Path filePath = Paths.get(absolutePath);
        Files.deleteIfExists(filePath);
    }

    /*
     * @Test
     * public void givenValidId_whenGetTraining_thenReturnTraining() {
     * long id = trainingRepository.findAll().get(0).getId();
     * Training result = trainingService.getTraining(id);
     * assertEquals("Training 1", result.getName());
     * 
     * }
     */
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
    /*
     * @Test
     * void givenValidId_whenGetTrainingById_thenReturnTraining() {
     * Training training = trainingRepository.findAll().get(0);
     * long id = training.getId();
     * Training result = trainingService.getTraining(id);
     * assertEquals(training.getId(), result.getId());
     * assertEquals(training.getName(), result.getName());
     * }
     */
}

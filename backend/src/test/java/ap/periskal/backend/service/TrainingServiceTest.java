package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;

import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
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

                Training training1 = new Training(null, false, "Training 1",
                                "Description of Training 1 in English", "Training 1 Nederlands",
                                "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
                                "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
                                "Description de la formation 1 en français", "", null);
                Training training2 = new Training(null, false, "Training 2",
                                "Description of Training 2 in English", "Training 2 Nederlands",
                                "Beschrijving van Training 2 in het Nederlands", "Training 2 Deutsch",
                                "Beschreibung von Training 2 auf Deutsch", "Formation 2 Français",
                                "Description de la formation 1 en français", "", null);

                trainingRepository.save(training1);
                trainingRepository.save(training2);

                mockFile = Mockito.mock(MultipartFile.class);
        }

        @Test
        void givenPopulatedDatabase_whenGetAllTraining_thenReturnCorrectSizeAndName() {

                List<TrainingBannerAdminDTO> trainings = trainingService.getAllTraining();

                assertEquals(trainings.size(), 2);
                assertEquals(trainings.get(0).getNameEnglish(), "Training 1");
                assertEquals(trainings.get(1).getNameEnglish(), "Training 2");

        }

        @Test
        void givenEmptyDatabase_whenGetAllTraining_thenReturnEmptyList() {

                trainingRepository.deleteAll();
                List<TrainingBannerAdminDTO> trainings = trainingService.getAllTraining();

                assertTrue(trainings.isEmpty());

        }

        @Test
        void givenValidId_whenGetTrainingById_thenReturnTraining() {
                Training training = trainingRepository.findAll().get(0);
                long id = training.getId();
                TrainingBannerAdminDTO result = trainingService.getTraining(id);
                assertEquals(training.getId(), result.getId());
                assertEquals(training.getNameEnglish(), result.getNameEnglish());
        }

        @Test
        public void givenValidId_whenGetTraining_thenReturnTraining() {
                long id = trainingRepository.findAll().get(0).getId();
                TrainingBannerAdminDTO result = trainingService.getTraining(id);
                assertEquals("Training 1", result.getNameEnglish());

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

        @Test
        void givenValidTrainingWithoutFile_whenSaveTraining_thenTrainingIsSaved()
                        throws Exception {
                TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training", "",
                                null, null,
                                null, null, null, null, null);

                Training savedTraining = trainingService.createTraining(trainingDTO, null);

                assertNotNull(savedTraining.getId());
                assertEquals("New Training", savedTraining.getNameEnglish());
                assertEquals("Description of new training", savedTraining.getDescriptionEnglish());
                assertTrue(savedTraining.getBannerPath().isEmpty());

                Optional<Training> foundTraining = trainingRepository.findById(savedTraining.getId());
                assertTrue(foundTraining.isPresent());
        }

        @Test
        void givenValidTrainingWithFile_whenSaveTraining_thenTrainingAndBannerAreSaved()
                        throws Exception {
                TrainingDTO trainingDTO = new TrainingDTO(false, "New Training", "Description of new training",
                                "uploads/test-image.jpg", null, null, null, null, null, null, null);

                when(mockFile.getOriginalFilename()).thenReturn("test-image.jpg");
                when(mockFile.getBytes()).thenReturn("dummy image content".getBytes());
                when(mockFile.isEmpty()).thenReturn(false);

                Training result = trainingService.createTraining(trainingDTO, mockFile);

                assertNotNull(result.getId());
                assertEquals("New Training", result.getNameEnglish());
                assertEquals("Description of new training", result.getDescriptionEnglish());
                assertNotNull(result.getBannerPath());
                assertTrue(result.getBannerPath().contains("test-image.jpg"));

                Optional<Training> foundTraining = trainingRepository.findById(result.getId());
                assertTrue(foundTraining.isPresent());

                String absolutePath = result.getBannerPath();
                Path filePath = Paths.get(absolutePath);
                Files.deleteIfExists(filePath);
        }

        @Test
        void givenUnkownId_whenGetTraining_thenThrowIllegalArgumentException() {
                long id = 999;
                IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
                        trainingService.getTraining(id);
                });
                assertEquals("Cannot find training with id: " + id, ex.getMessage());
        }

        @Test
        void givenValidTrainingWithModulesWithComponents_whenCreateTraining_thenReturnTraining_service()
                        throws Exception {
                Component component1 = new Component(0L, false, "", "", "New Component 1",
                                null, null, null, null, null, null, null, null, null, null);
                Component component2 = new Component(0L, false, "", "", "New Component 2",
                                null, null, null, null, null, null, null, null, null, null);
                Component component3 = new Component(0L, false, "", "", "New Component 3",
                                null, null, null, null, null, null, null, null, null, null);
                Component component4 = new Component(0L, false, "", "", "New Component 4",
                                null, null, null, null, null, null, null, null, null, null);

                Module module1 = new Module(0L, false, "New Module 1", "New Module 1Description", null, null, null,
                                null, null,
                                null, null,
                                new ArrayList<>(List.of(component1, component2)));
                Module module2 = new Module(0L, false, "New Module 2", "New Module 2Description", null, null, null,
                                null, null,
                                null, null,
                                new ArrayList<>(List.of(component3, component4)));

                TrainingDTO trainingDTO = new TrainingDTO(
                                false,
                                "New Training English",
                                "Training description in English",
                                "",
                                "Nieuwe Training Nederlands",
                                "Trainingsbeschrijving in het Nederlands",
                                "Neue Schulung Deutsch",
                                "Schulungsbeschreibung auf Deutsch",
                                "Nouvelle Formation Français",
                                "Description de la formation en français",
                                List.of(
                                                new ModuleDTO(1L, module1.getActive(), module1.getNameEnglish(),
                                                                module1.getDescriptionEnglish(), module1.getNameDutch(),
                                                                module1.getDescriptionDutch(),
                                                                module1.getNameGerman(), module1.getDescriptionGerman(),
                                                                module1.getNameFrench(),
                                                                module1.getDescriptionFrench(), null,
                                                                new ArrayList<>()),
                                                new ModuleDTO(2L, module2.getActive(), module1.getNameEnglish(),
                                                                module1.getDescriptionEnglish(), module1.getNameDutch(),
                                                                module1.getDescriptionDutch(),
                                                                module1.getNameGerman(), module1.getDescriptionGerman(),
                                                                module1.getNameFrench(),
                                                                module1.getDescriptionFrench(), null,
                                                                new ArrayList<>())));

                Training savedTraining = trainingService.createTraining(trainingDTO, null);

                assertNotNull(savedTraining.getId());
                assertEquals(trainingDTO.isActive(), savedTraining.getActive());
                assertEquals(trainingDTO.getNameEnglish(), savedTraining.getNameEnglish());
                assertEquals(trainingDTO.getDescriptionEnglish(),
                                savedTraining.getDescriptionEnglish());
                assertEquals(trainingDTO.getBannerPath(), savedTraining.getBannerPath());

                for (Module savedModule : savedTraining.getModules()) {
                        ModuleDTO expectedModule = trainingDTO.getModules().stream()
                                        .filter(m -> m.getNameEnglish().equals(savedModule.getNameEnglish()))
                                        .findFirst()
                                        .orElseThrow();

                        assertEquals(expectedModule.isActive(), savedModule.getActive());
                        assertEquals(expectedModule.getNameEnglish(), savedModule.getNameEnglish());
                        assertEquals(expectedModule.getDescriptionEnglish(), savedModule.getDescriptionEnglish());
                        assertEquals(expectedModule.getNameDutch(), savedModule.getNameDutch());
                        assertEquals(expectedModule.getDescriptionDutch(), savedModule.getDescriptionDutch());
                        assertEquals(expectedModule.getNameGerman(), savedModule.getNameGerman());
                        assertEquals(expectedModule.getDescriptionGerman(), savedModule.getDescriptionGerman());
                        assertEquals(expectedModule.getNameFrench(), savedModule.getNameFrench());
                        assertEquals(expectedModule.getDescriptionFrench(), savedModule.getDescriptionFrench());
                        assertEquals(savedTraining, savedModule.getTraining());

                        assertEquals(expectedModule.getComponents().size(),
                                        savedModule.getComponents().size());

                        for (Component savedComponent : savedModule.getComponents()) {
                                ComponentDTO expectedComponent = expectedModule.getComponents().stream()
                                                .filter(c -> c.getTextEnglish().equals(savedComponent.getTextEnglish()))
                                                .findFirst()
                                                .orElseThrow();

                                assertEquals(expectedComponent.isActive(), savedComponent.getActive());
                                assertEquals(expectedComponent.getTextEnglish(), savedComponent.getTextEnglish());
                                assertEquals(expectedComponent.getImagePathEnglish(),
                                                savedComponent.getImagePathEnglish());
                                assertEquals(expectedComponent.getVideoPathEnglish(),
                                                savedComponent.getVideoPathEnglish());
                                assertEquals(savedModule, savedComponent.getModule());
                        }
                }

                Optional<Training> foundTraining = trainingRepository.findById(savedTraining.getId());
                assertTrue(foundTraining.isPresent());

                trainingRepository.deleteById(savedTraining.getId());
        }

        @Test
        void givenTrainingWithValidImage_whenGetTraining_thenReturnsCorrectDTO() throws IOException {

                String validImagePath = "uploads/test-banner.jpg";
                Training training = new Training(null, true, "Training Name", "Training Description", validImagePath,
                                null,
                                validImagePath, validImagePath, validImagePath, validImagePath, validImagePath, null);
                trainingRepository.save(training);

                Long trainingId = training.getId();
                assertNotNull(trainingId, "Training ID should not be null");

                try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
                        byte[] dummyImageBytes = "dummy image content".getBytes();
                        mockedFiles.when(() -> Files.readAllBytes(Paths.get(validImagePath)))
                                        .thenReturn(dummyImageBytes);

                        TrainingBannerAdminDTO result = trainingService.getTraining(trainingId);

                        assertNotNull(result.getBannerBase64(), "Banner base64 should not be null");
                        assertTrue(result.getBannerBase64().startsWith("data:image/jpeg;base64,"));

                        String expectedBase64Content = "data:image/jpeg;base64,"
                                        + Base64.getEncoder().encodeToString(dummyImageBytes);
                        assertEquals(expectedBase64Content, result.getBannerBase64());
                }
        }

        @Test
        void givenPopulatedDatabaseWithActiveTrainings_whenGetActiveTrainingForUser_thenReturnOnlyActiveTrainings() {
                Training activeTraining = new Training(null, true, "Active Training", "Active Training Description", "",
                                null,
                                null, null, null, null, null, null);
                Training inactiveTraining = new Training(null, false, "Inactive Training",
                                "Inactive Training Description", "",
                                null, null, null, null, null, null, null);
                trainingRepository.save(activeTraining);
                trainingRepository.save(inactiveTraining);

                List<TrainingBannerDTO> activeTrainings = trainingService.getAllActiveTrainingForUser("en");

                assertEquals(1, activeTrainings.size());
                assertEquals("Active Training", activeTrainings.get(0).getName());
        }

        @Test
        void givenPopulatedDatabaseWithoutActiveTrainings_whenGetActiveTrainingForUser_thenReturnEmptyList() {
                Training inactiveTraining = new Training(null, false, "Inactive Training",
                                "Inactive Training Description", "",
                                null, null, null, null, null, null, null);
                trainingRepository.save(inactiveTraining);

                List<TrainingBannerDTO> activeTrainings = trainingService.getAllActiveTrainingForUser("en");

                assertTrue(activeTrainings.isEmpty());
        }

        @Test
        void givenEmptyDatabase_whenGetActiveTrainingForUser_thenReturnEmptyList() {
                trainingRepository.deleteAll();

                List<TrainingBannerDTO> activeTrainings = trainingService.getAllActiveTrainingForUser("en");

                assertTrue(activeTrainings.isEmpty());
        }

        @Test
        void givenPopulatedDatabaseWithActiveTrainingsWithDutch_whenGetActiveTrainingForUser_thenReturnOnlyActiveTrainings() {
                Training activeTraining = new Training(null, true, "Active Training", "Active Training Description", "",
                                "",
                                null, null, null, "dutch", "dutch", null);
                Training inactiveTraining = new Training(null, false, "Inactive Training",
                                "Inactive Training Description", "",
                                null, null, null, null, null, null, null);
                trainingRepository.save(activeTraining);
                trainingRepository.save(inactiveTraining);

                List<TrainingBannerDTO> activeTrainings = trainingService.getAllActiveTrainingForUser("nl");

                assertEquals(1, activeTrainings.size());
                assertEquals("dutch", activeTrainings.get(0).getName());
        }

        @Test
        void givenPopulatedDatabaseWithActiveTrainingsWithoutDutch_whenGetActiveTrainingForUser_thenReturnOnlyActiveTrainings() {
                Training activeTraining = new Training(null, true, "Active Training", "Active Training Description", "",
                                "",
                                null, null, null, null, null, null);
                Training inactiveTraining = new Training(null, false, "Inactive Training",
                                "Inactive Training Description", "",
                                null, null, null, null, null, null, null);
                trainingRepository.save(activeTraining);
                trainingRepository.save(inactiveTraining);

                List<TrainingBannerDTO> activeTrainings = trainingService.getAllActiveTrainingForUser("nl");

                assertEquals(1, activeTrainings.size());
                assertEquals("Active Training", activeTrainings.get(0).getName());
        }

        @Test
        void givenPopulatedDatabaseWithActiveTrainingsWithGerman_whenGetActiveTrainingForUser_thenReturnOnlyActiveTrainings() {
                Training activeTraining = new Training(null, true, "Active Training", "Active Training Description", "",
                                "german",
                                "german", null, null, "dutch", "dutch", null);
                Training inactiveTraining = new Training(null, false, "Inactive Training",
                                "Inactive Training Description", "",
                                null, null, null, null, null, null, null);
                trainingRepository.save(activeTraining);
                trainingRepository.save(inactiveTraining);

                List<TrainingBannerDTO> activeTrainings = trainingService.getAllActiveTrainingForUser("de");

                assertEquals(1, activeTrainings.size());
                assertEquals("german", activeTrainings.get(0).getName());
        }

        @Test
        void givenPopulatedDatabaseWithActiveTrainingsWithoutGerman_whenGetActiveTrainingForUser_thenReturnOnlyActiveTrainings() {
                Training activeTraining = new Training(null, true, "Active Training", "Active Training Description", "",
                                "",
                                null, null, null, null, null, null);
                Training inactiveTraining = new Training(null, false, "Inactive Training",
                                "Inactive Training Description", "",
                                null, null, null, null, null, null, null);
                trainingRepository.save(activeTraining);
                trainingRepository.save(inactiveTraining);

                List<TrainingBannerDTO> activeTrainings = trainingService.getAllActiveTrainingForUser("de");

                assertEquals(1, activeTrainings.size());
                assertEquals("Active Training", activeTrainings.get(0).getName());
        }

        @Test
        void givenPopulatedDatabaseWithActiveTrainingsWithfrench_whenGetActiveTrainingForUser_thenReturnOnlyActiveTrainings() {
                Training activeTraining = new Training(null, true, "Active Training", "Active Training Description", "",
                                "",
                                null, "french", "french", "dutch", "dutch", null);
                Training inactiveTraining = new Training(null, false, "Inactive Training",
                                "Inactive Training Description", "",
                                null, null, null, null, null, null, null);
                trainingRepository.save(activeTraining);
                trainingRepository.save(inactiveTraining);

                List<TrainingBannerDTO> activeTrainings = trainingService.getAllActiveTrainingForUser("fr");

                assertEquals(1, activeTrainings.size());
                assertEquals("french", activeTrainings.get(0).getName());
        }

        @Test
        void givenPopulatedDatabaseWithActiveTrainingsWithoutFrench_whenGetActiveTrainingForUser_thenReturnOnlyActiveTrainings() {
                Training activeTraining = new Training(null, true, "Active Training", "Active Training Description", "",
                                "",
                                null, null, null, null, null, null);
                Training inactiveTraining = new Training(null, false, "Inactive Training",
                                "Inactive Training Description", "",
                                null, null, null, null, null, null, null);
                trainingRepository.save(activeTraining);
                trainingRepository.save(inactiveTraining);

                List<TrainingBannerDTO> activeTrainings = trainingService.getAllActiveTrainingForUser("fr");

                assertEquals(1, activeTrainings.size());
                assertEquals("Active Training", activeTrainings.get(0).getName());
        }

}

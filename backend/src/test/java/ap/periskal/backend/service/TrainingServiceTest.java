package ap.periskal.backend.service;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.testdata.ModuleDTOBuilder;
import ap.periskal.backend.testdata.TrainingDTOBuilder;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional
public class TrainingServiceTest {

        private final TrainingRepository trainingRepository;
        private final ModuleRepository moduleRepository;
        private final TrainingService trainingService;
        private MultipartFile mockFile;

        private static final String TRAINING_NAME_1 = "Training 1";
        private static final String TRAINING_DESC_1 = "Description of Training 1 in English";
        private static final String TRAINING_NAME_2 = "Training 2";
        private static final String TRAINING_DESC_2 = "Description of Training 2 in English";

        public TrainingServiceTest(TrainingRepository trainingRepository, ModuleRepository moduleRepository,
                        TrainingService trainingService) {
                this.trainingRepository = trainingRepository;
                this.moduleRepository = moduleRepository;
                this.trainingService = trainingService;
        }

        @BeforeEach
        void setUp() {
                moduleRepository.deleteAll();
                trainingRepository.deleteAll();

                Training training1 = createTraining(TRAINING_NAME_1, TRAINING_DESC_1, "Training 1 Nederlands",
                                "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
                                "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
                                "Description de la formation 1 en français");
                Training training2 = createTraining(TRAINING_NAME_2, TRAINING_DESC_2, "Training 2 Nederlands",
                                "Beschrijving van Training 2 in het Nederlands", "Training 2 Deutsch",
                                "Beschreibung von Training 2 auf Deutsch", "Formation 2 Français",
                                "Description de la formation 2 en français");

                trainingRepository.saveAll(List.of(training1, training2));

                mockFile = Mockito.mock(MultipartFile.class);
        }

        @Test
        void givenPopulatedDatabase_whenGetAllTraining_thenReturnCorrectSizeAndNames() {
                // When
                List<TrainingBannerAdminDTO> trainings = trainingService.getAllTraining();

                // Then
                assertThat(trainings)
                                .hasSize(2)
                                .extracting(TrainingBannerAdminDTO::getNameEnglish)
                                .containsExactlyInAnyOrder(TRAINING_NAME_1, TRAINING_NAME_2);
        }

        @Test
        void givenEmptyDatabase_whenGetAllTraining_thenThrowTrainingNotFoundException() {
                trainingRepository.deleteAll();

                assertThatThrownBy(() -> trainingService.getAllTraining())
                                .isInstanceOf(TrainingNotFoundException.class)
                                .hasMessage("No trainings found.");
        }

        @Test
        void givenValidId_whenGetTraining_thenReturnTraining() {
                // Given
                Training training = trainingRepository.findAll().get(0);
                Long id = training.getId();

                // When
                TrainingBannerAdminDTO result = trainingService.getTraining(id);

                // Then
                assertThat(result)
                                .isNotNull()
                                .extracting(TrainingBannerAdminDTO::getId, TrainingBannerAdminDTO::getNameEnglish)
                                .containsExactly(id, training.getNameEnglish());
        }

        @Test
        void givenUnknownId_whenGetTraining_thenThrowTrainingNotFoundException() {
                // Given
                Long id = 999L;

                // When & Then
                assertThatThrownBy(() -> trainingService.getTraining(id))
                                .isInstanceOf(TrainingNotFoundException.class)
                                .hasMessage("Cannot find training with id: " + id);
        }

        @Test
        void givenValidTrainingWithoutFile_whenCreateTraining_thenTrainingIsSaved() throws Exception {
                // Given
                TrainingDTO trainingDTO = new TrainingDTOBuilder()
                                .withActive(false)
                                .withNameEnglish("New Training")
                                .withDescriptionEnglish("Description of new training")
                                .withBannerPath("")
                                .build();

                // When
                TrainingDTO savedTraining = trainingService.createTraining(trainingDTO, null);

                // Then
                assertThat(savedTraining).isNotNull();
                assertThat(savedTraining.getId()).isNotNull();
                assertThat(savedTraining)
                                .extracting(TrainingDTO::getNameEnglish, TrainingDTO::getDescriptionEnglish,
                                                TrainingDTO::getBannerPath)
                                .containsExactly("New Training", "Description of new training", "");

                Optional<Training> foundTraining = trainingRepository.findById(savedTraining.getId());
                assertThat(foundTraining).isPresent();
        }

        @Test
        void givenValidTrainingWithFile_whenCreateTraining_thenTrainingAndBannerAreSaved() throws Exception {
                String expectedDir = trainingService.uploadDirBanner;
                String expectedExtension = "jpg";
                TrainingDTO trainingDTO = new TrainingDTOBuilder()
                                .withActive(false)
                                .withNameEnglish("New Training")
                                .withDescriptionEnglish("Description of new training")
                                .build();
                when(mockFile.getOriginalFilename()).thenReturn("test-image.jpg");
                when(mockFile.getBytes()).thenReturn("dummy image content".getBytes());
                when(mockFile.isEmpty()).thenReturn(false);

                TrainingDTO result = trainingService.createTraining(trainingDTO, mockFile);

                String bannerPath = result.getBannerPath();
                assertThat(bannerPath)
                                .startsWith(expectedDir)
                                .endsWith("." + expectedExtension);
                assertThat(result)
                                .extracting(TrainingDTO::getNameEnglish, TrainingDTO::getDescriptionEnglish)
                                .containsExactly("New Training", "Description of new training");

                Path filePath = Paths.get(bannerPath);
                Files.deleteIfExists(filePath);
        }

        @Test
        void givenTrainingWithValidModulesAndComponents_whenCreateTraining_thenReturnTraining() throws Exception {
                // Given
                ComponentDTO component1 = ComponentDTO.builder().textEnglish("New Component 1").build();
                ComponentDTO component2 = ComponentDTO.builder().textEnglish("New Component 2").build();
                ModuleDTO module1 = new ModuleDTOBuilder()
                                .withNameEnglish("New Module 1")
                                .withDescriptionEnglish("New Module 1 Description")
                                .withComponents(List.of(component1, component2))
                                .build();

                ComponentDTO component3 = ComponentDTO.builder().textEnglish("New Component 3").build();
                ComponentDTO component4 = ComponentDTO.builder().textEnglish("New Component 4").build();
                ModuleDTO module2 = new ModuleDTOBuilder()
                                .withNameEnglish("New Module 2")
                                .withDescriptionEnglish("New Module 2 Description")
                                .withComponents(List.of(component3, component4))
                                .build();

                TrainingDTO trainingDTO = new TrainingDTOBuilder()
                                .withActive(false)
                                .withNameEnglish("New Training")
                                .withDescriptionEnglish("Training description")
                                .withModules(List.of(module1, module2))
                                .build();

                // When
                TrainingDTO savedTraining = trainingService.createTraining(trainingDTO, null);

                // Then
                assertThat(savedTraining).isNotNull();
                assertThat(savedTraining.getId()).isNotNull();
                assertThat(savedTraining)
                                .extracting(TrainingDTO::getNameEnglish, TrainingDTO::getDescriptionEnglish)
                                .containsExactly("New Training", "Training description");

                assertThat(savedTraining.getModules())
                                .hasSize(2)
                                .extracting(ModuleDTO::getNameEnglish)
                                .containsExactlyInAnyOrder("New Module 1", "New Module 2");

                assertThat(savedTraining.getModules().get(0).getComponents())
                                .hasSize(2)
                                .extracting(ComponentDTO::getTextEnglish)
                                .containsExactlyInAnyOrder("New Component 1", "New Component 2");
        }

        @Test
        void givenTrainingWithValidImage_whenGetTraining_thenReturnsCorrectDTO() throws IOException {
                String validImagePath = "uploads/test-banner.jpg";
                Training training = createTraining("Training Name", "Training Description", null, null, null, null,
                                null, null);
                training.setBannerPath(validImagePath);
                training = trainingRepository.save(training);
                Long trainingId = training.getId();

                byte[] dummyImageBytes = "dummy image content".getBytes();
                try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
                        mockedFiles.when(() -> Files.readAllBytes(Paths.get(validImagePath)))
                                        .thenReturn(dummyImageBytes);

                        TrainingBannerAdminDTO result = trainingService.getTraining(trainingId);

                        assertThat(result.getBannerBase64())
                                        .isNotNull()
                                        .startsWith("data:image/jpeg;base64,");

                        String expectedBase64Content = "data:image/jpeg;base64,"
                                        + Base64.getEncoder().encodeToString(dummyImageBytes);
                        assertThat(result.getBannerBase64()).isEqualTo(expectedBase64Content);
                }
        }

        @ParameterizedTest
        @ValueSource(strings = { "en", "nl", "de", "fr" })
        void givenActiveTrainingWithLanguage_whenGetActiveTrainingForUser_thenReturnCorrectName(String lang) {
                trainingRepository.deleteAll();
                Training activeTraining = createTrainingWithLanguage(true, "Active Training", "Description",
                                "Dutch Name", "Dutch Desc", "German Name", "German Desc", "French Name", "French Desc");
                trainingRepository.save(activeTraining);
                List<TrainingBannerDTO> activeTrainings = trainingService.getActiveTrainingForUser(lang);

                assertThat(activeTrainings).hasSize(1);

                String expectedName = switch (lang) {
                        case "nl" -> activeTraining.getNameDutch();
                        case "de" -> activeTraining.getNameGerman();
                        case "fr" -> activeTraining.getNameFrench();
                        case "en" -> activeTraining.getNameEnglish();
                        default -> throw new IllegalStateException("Unexpected language: " + lang);
                };

                assertThat(activeTrainings.get(0).getName()).isEqualTo(expectedName);
        }



        private Training createTraining(String nameEnglish, String descriptionEnglish,
                        String nameDutch, String descriptionDutch,
                        String nameGerman, String descriptionGerman,
                        String nameFrench, String descriptionFrench) {
                return new Training(null, false, nameEnglish, descriptionEnglish, "",
                                nameDutch, descriptionDutch, nameGerman, descriptionGerman, nameFrench,
                                descriptionFrench, null);
        }

        private Training createTrainingWithLanguage(boolean active, String nameEnglish, String descriptionEnglish,
                        String nameDutch, String descriptionDutch,
                        String nameGerman, String descriptionGerman,
                        String nameFrench, String descriptionFrench) {
                Training training = new Training(null, active, nameEnglish, descriptionEnglish, "",
                                nameDutch, descriptionDutch, nameGerman, descriptionGerman, nameFrench,
                                descriptionFrench, null);
                return training;
        }
}
package ap.periskal.backend.service;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.dto.OptionDTO;
import ap.periskal.backend.dto.QuestionDTO;
import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.exception.io.FileReadException;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.validation.training.DuplicateTrainingException;
import ap.periskal.backend.exception.validation.training.InvalidTrainingDataException;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional
class TrainingServiceTest {

        private final TrainingRepository trainingRepository;
        private final ModuleRepository moduleRepository;
        private final TrainingService trainingService;
        private MultipartFile mockFile;

        private static final String TRAINING_NAME_1 = "Training 1";
        private static final String TRAINING_DESC_1 = "Description of Training 1 in English";
        private static final String TRAINING_NAME_2 = "Training 2";
        private static final String TRAINING_DESC_2 = "Description of Training 2 in English";

        TrainingServiceTest(TrainingRepository trainingRepository, ModuleRepository moduleRepository,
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
                                "Description de la formation 1 en français", 50L);
                Training training2 = createTraining(TRAINING_NAME_2, TRAINING_DESC_2, "Training 2 Nederlands",
                                "Beschrijving van Training 2 in het Nederlands", "Training 2 Deutsch",
                                "Beschreibung von Training 2 auf Deutsch", "Formation 2 Français",
                                "Description de la formation 2 en français", null);

                trainingRepository.saveAll(List.of(training1, training2));

                mockFile = mock(MultipartFile.class);
        }

        // region --- Creation Tests ---

        @Test
        void givenValidTrainingWithoutFile_whenCreateTraining_thenTrainingIsSaved() throws Exception {
                TrainingDTO trainingDTO = TrainingDTO.builder()
                                .active(false)
                                .nameEnglish("New Training")
                                .descriptionEnglish("Description of new training")
                                .examPrice(100L)
                                .build();

                TrainingDTO savedTraining = trainingService.createTraining(trainingDTO, null, null, null, null);

                assertThat(savedTraining).isNotNull();
                assertThat(savedTraining.getId()).isNotNull();
                assertThat(savedTraining)
                                .extracting(TrainingDTO::getNameEnglish, TrainingDTO::getDescriptionEnglish,
                                                TrainingDTO::getExamPrice)
                                .containsExactly("New Training", "Description of new training", 100L);

                Optional<Training> foundTraining = trainingRepository.findById(savedTraining.getId());
                assertThat(foundTraining).isPresent();
                assertThat(foundTraining.get().getNameEnglish()).isEqualTo("New Training");
                assertThat(foundTraining.get().getExamPrice()).isEqualTo(100L);
                assertThat(foundTraining.get().getBannerImage()).isNull();
        }

        @Test
        void givenTrainingWithModulesHavingQuestions_whenCreateTraining_thenReturnTrainingWithModulesAndQuestions()
                        throws Exception {
                QuestionDTO questionDTO = QuestionDTO.builder()
                                .textEnglish("What is 2+2?")
                                .options(List.of(
                                                OptionDTO.builder().textEnglish("3").isCorrect(false).build(),
                                                OptionDTO.builder().textEnglish("4").isCorrect(true).build()))
                                .build();

                ModuleDTO moduleDTO = ModuleDTO.builder()
                                .nameEnglish("Test Module")
                                .descriptionEnglish("Test Module Description")
                                .questions(List.of(questionDTO))
                                .build();

                TrainingDTO trainingDTO = TrainingDTO.builder()
                                .nameEnglish("New Training")
                                .descriptionEnglish("New Training Description")
                                .examPrice(75L)
                                .modules(List.of(moduleDTO))
                                .build();

                Map<String, MultipartFile> questionImages = new HashMap<>();
                MultipartFile questionImage = mock(MultipartFile.class);
                when(questionImage.getOriginalFilename()).thenReturn("question-image.jpg");
                when(questionImage.getBytes()).thenReturn("dummy image content".getBytes());
                when(questionImage.isEmpty()).thenReturn(false);
                questionImages.put("questionImages[0][0][en]", questionImage);

                TrainingDTO createdTraining = trainingService.createTraining(trainingDTO, null, null, null,
                                questionImages);

                assertThat(createdTraining).isNotNull();
                assertThat(createdTraining.getExamPrice()).isEqualTo(75L);
                assertThat(createdTraining.getModules()).hasSize(1);
                assertThat(createdTraining.getModules().get(0).getQuestions()).hasSize(1);
                assertThat(createdTraining.getModules().get(0).getQuestions().get(0).getTextEnglish())
                                .isEqualTo("What is 2+2?");
                assertThat(createdTraining.getModules().get(0).getQuestions().get(0).getOptions()).hasSize(2);
                assertThat(createdTraining.getModules().get(0).getQuestions().get(0).getOptions().get(1)
                                .getTextEnglish()).isEqualTo("4");
                assertThat(createdTraining.getModules().get(0).getQuestions().get(0).getPictureEnglish())
                                .isNotNull();
        }

        @Test
        void givenValidTrainingWithFile_whenCreateTraining_thenTrainingAndBannerAreSaved() throws Exception {
                TrainingDTO trainingDTO = TrainingDTO.builder()
                                .active(false)
                                .nameEnglish("New Training")
                                .descriptionEnglish("Description of new training")
                                .examPrice(0L)
                                .build();
                when(mockFile.getOriginalFilename()).thenReturn("test-image.jpg");
                when(mockFile.getBytes()).thenReturn("dummy image content".getBytes());
                when(mockFile.isEmpty()).thenReturn(false);

                TrainingDTO result = trainingService.createTraining(trainingDTO, mockFile, null, null, null);

                assertThat(result).isNotNull();
                assertThat(result.getId()).isNotNull();
                assertThat(result)
                                .extracting(TrainingDTO::getNameEnglish, TrainingDTO::getDescriptionEnglish,
                                                TrainingDTO::getExamPrice)
                                .containsExactly("New Training", "Description of new training", 0L);

                Optional<Training> foundTraining = trainingRepository.findById(result.getId());
                assertThat(foundTraining).isPresent();
                assertThat(foundTraining.get().getBannerImage()).isNotNull();
                assertThat(foundTraining.get().getBannerImage()).isEqualTo("dummy image content".getBytes());
                assertThat(foundTraining.get().getExamPrice()).isEqualTo(0L);
        }

        @Test
        void givenTrainingWithValidModulesAndComponents_whenCreateTraining_thenReturnTraining() throws Exception {
                ComponentDTO component1 = ComponentDTO.builder().textEnglish("New Component 1").build();
                ComponentDTO component2 = ComponentDTO.builder().textEnglish("New Component 2").build();
                ModuleDTO module1 = ModuleDTO.builder()
                                .nameEnglish("New Module 1")
                                .descriptionEnglish("New Module 1 Description")
                                .components(List.of(component1, component2))
                                .build();
                ComponentDTO component3 = ComponentDTO.builder().textEnglish("New Component 3").build();
                ComponentDTO component4 = ComponentDTO.builder().textEnglish("New Component 4").build();
                ModuleDTO module2 = ModuleDTO.builder()
                                .nameEnglish("New Module 2")
                                .descriptionEnglish("New Module 2 Description")
                                .components(List.of(component3, component4))
                                .build();
                TrainingDTO trainingDTO = TrainingDTO.builder()
                                .active(false)
                                .nameEnglish("New Training")
                                .descriptionEnglish("Training description")
                                .examPrice(100L)
                                .modules(List.of(module1, module2))
                                .build();

                TrainingDTO savedTraining = trainingService.createTraining(trainingDTO, null, null, null, null);

                assertThat(savedTraining).isNotNull();
                assertThat(savedTraining.getId()).isNotNull();
                assertThat(savedTraining)
                                .extracting(TrainingDTO::getNameEnglish, TrainingDTO::getDescriptionEnglish,
                                                TrainingDTO::getExamPrice)
                                .containsExactly("New Training", "Training description", 100L);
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
        void givenInvalidTrainingDTO_whenCreateTraining_thenThrowInvalidTrainingDataException() {
                TrainingDTO invalidDTO = TrainingDTO.builder()
                                .nameEnglish("")
                                .descriptionEnglish("Description")
                                .build();

                assertThatThrownBy(() -> trainingService.createTraining(invalidDTO, null, null, null, null))
                                .isInstanceOf(InvalidTrainingDataException.class)
                                .hasMessage("Training name cannot be null or empty");
        }

        @Test
        void givenDuplicateTrainingName_whenCreateTraining_thenThrowDuplicateTrainingException() {
                TrainingDTO duplicateDTO = TrainingDTO.builder()
                                .nameEnglish(TRAINING_NAME_1)
                                .descriptionEnglish("New Description")
                                .build();

                assertThatThrownBy(() -> trainingService.createTraining(duplicateDTO, null, null, null, null))
                                .isInstanceOf(DuplicateTrainingException.class)
                                .hasMessage("Training with name '" + TRAINING_NAME_1 + "' already exists");
        }

        @Test
        void givenTrainingWithComponentImages_whenCreateTraining_thenImagesAreSaved() throws Exception {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("Component Text")
                                .active(true)
                                .build();
                ModuleDTO moduleDTO = ModuleDTO.builder()
                                .nameEnglish("Test Module")
                                .descriptionEnglish("Module Description")
                                .active(true)
                                .components(List.of(componentDTO))
                                .build();
                TrainingDTO trainingDTO = TrainingDTO.builder()
                                .nameEnglish("New Training")
                                .descriptionEnglish("Training Description")
                                .modules(List.of(moduleDTO))
                                .build();

                Map<String, MultipartFile> componentImages = new HashMap<>();
                MultipartFile componentImage = mock(MultipartFile.class);
                when(componentImage.getOriginalFilename()).thenReturn("component-image.jpg");
                when(componentImage.getBytes()).thenReturn("component image content".getBytes());
                when(componentImage.isEmpty()).thenReturn(false);
                componentImages.put("componentImages[0][0][English]", componentImage);

                TrainingDTO createdTraining = trainingService.createTraining(trainingDTO, null, componentImages, null,
                                null);

                assertThat(createdTraining).isNotNull();
                assertThat(createdTraining.getModules()).hasSize(1);
                assertThat(createdTraining.getModules().get(0).getComponents()).hasSize(1);

                Optional<Training> foundTraining = trainingRepository.findById(createdTraining.getId());
                assertThat(foundTraining).isPresent();
                assertThat(foundTraining.get().getModules()).hasSize(1);
                assertThat(foundTraining.get().getModules().get(0).getComponents()).hasSize(1);
                assertThat(foundTraining.get().getModules().get(0).getComponents().get(0).getImageEnglish())
                                .isEqualTo("component image content".getBytes());
        }

        @Test
        void givenTrainingWithFailingComponentImage_whenCreateTraining_thenThrowFileReadException() throws Exception {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("Component Text")
                                .active(true)
                                .build();
                ModuleDTO moduleDTO = ModuleDTO.builder()
                                .nameEnglish("Test Module")
                                .descriptionEnglish("Module Description")
                                .active(true)
                                .components(List.of(componentDTO))
                                .build();
                TrainingDTO trainingDTO = TrainingDTO.builder()
                                .nameEnglish("New Training")
                                .descriptionEnglish("Training Description")
                                .modules(List.of(moduleDTO))
                                .build();

                Map<String, MultipartFile> componentImages = new HashMap<>();
                MultipartFile componentImage = mock(MultipartFile.class);
                when(componentImage.getOriginalFilename()).thenReturn("component-image.jpg");
                when(componentImage.getBytes()).thenThrow(new java.io.IOException("IO error"));
                when(componentImage.isEmpty()).thenReturn(false);
                componentImages.put("componentImages[0][0][English]", componentImage);

                assertThatThrownBy(() -> trainingService.createTraining(trainingDTO, null, componentImages, null, null))
                                .isInstanceOf(FileReadException.class)
                                .hasMessage("Failed to read image file for component");
        }

        // endregion
        // region --- Update Tests ---

        @Test
        void givenExistingTrainingIdAndValidData_whenUpdateTraining_thenReturnUpdatedTraining() throws Exception {
                Training existingTraining = trainingRepository.findAll().stream().findFirst()
                                .orElseThrow(() -> new TrainingNotFoundException("No training found"));
                Long id = existingTraining.getId();
                TrainingDTO updateDTO = TrainingDTO.builder()
                                .nameEnglish("Updated Training")
                                .descriptionEnglish("Updated Description")
                                .active(true)
                                .examDuration(180L)
                                .minimumExamScore(80L)
                                .examPrice(200L)
                                .examActive(true)
                                .build();
                TrainingDTO updatedTraining = trainingService.updateTraining(id, updateDTO, null);
                assertThat(updatedTraining)
                                .isNotNull()
                                .extracting(TrainingDTO::getId, TrainingDTO::getNameEnglish,
                                                TrainingDTO::getDescriptionEnglish, TrainingDTO::isActive,
                                                TrainingDTO::getExamDuration, TrainingDTO::getMinimumExamScore,
                                                TrainingDTO::getExamPrice, TrainingDTO::isExamActive)
                                .containsExactly(id, "Updated Training", "Updated Description", true, 180L, 80L, 200L,
                                                true);
        }

        @Test
        void givenNonExistingTrainingId_whenUpdateTraining_thenThrowTrainingNotFoundException() {
                Long invalidId = 999L;
                TrainingDTO updateDTO = TrainingDTO.builder()
                                .nameEnglish("Updated Training")
                                .descriptionEnglish("Updated Description")
                                .build();

                assertThatThrownBy(() -> trainingService.updateTraining(invalidId, updateDTO, null))
                                .isInstanceOf(TrainingNotFoundException.class)
                                .hasMessage("Training not found with ID: " + invalidId);
        }

        @Test
        void givenDuplicateNameOnUpdate_whenUpdateTraining_thenThrowDuplicateTrainingException() throws Exception {
                List<Training> trainings = trainingRepository.findAll();
                Training trainingToUpdate = trainings.get(0);
                String existingName = trainings.get(1).getNameEnglish();
                TrainingDTO updateDTO = TrainingDTO.builder()
                                .nameEnglish(existingName)
                                .descriptionEnglish("Updated Description")
                                .build();

                assertThatThrownBy(() -> trainingService.updateTraining(trainingToUpdate.getId(), updateDTO, null))
                                .isInstanceOf(DuplicateTrainingException.class)
                                .hasMessage("Training with name '" + existingName + "' already exists");
        }

        @Test
        void givenExistingTrainingIdAndValidData_whenUpdateTrainingWithMultipleLanguages_thenReturnUpdatedTraining()
                        throws Exception {
                Training existingTraining = trainingRepository.findAll().get(0);
                Long id = existingTraining.getId();

                TrainingDTO updateDTO = TrainingDTO.builder()
                                .nameEnglish("Updated Training English")
                                .descriptionEnglish("Updated Description in English")
                                .nameDutch("Updated Training Nederlands")
                                .descriptionDutch("Updated Description in Dutch")
                                .nameGerman("Updated Training Deutsch")
                                .descriptionGerman("Updated Description in German")
                                .nameFrench("Updated Formation Français")
                                .descriptionFrench("Updated Description en Français")
                                .active(true)
                                .examPrice(150L)
                                .build();

                TrainingDTO updatedTraining = trainingService.updateTraining(id, updateDTO, null);

                assertThat(updatedTraining)
                                .isNotNull()
                                .extracting(TrainingDTO::getId, TrainingDTO::getNameEnglish,
                                                TrainingDTO::getDescriptionEnglish,
                                                TrainingDTO::getNameDutch, TrainingDTO::getDescriptionDutch,
                                                TrainingDTO::getNameGerman, TrainingDTO::getDescriptionGerman,
                                                TrainingDTO::getNameFrench, TrainingDTO::getDescriptionFrench,
                                                TrainingDTO::getExamPrice)
                                .containsExactly(id,
                                                "Updated Training English", "Updated Description in English",
                                                "Updated Training Nederlands", "Updated Description in Dutch",
                                                "Updated Training Deutsch", "Updated Description in German",
                                                "Updated Formation Français", "Updated Description en Français",
                                                150L);

                Optional<Training> foundTraining = trainingRepository.findById(id);
                assertThat(foundTraining).isPresent();
                assertThat(foundTraining.get().getNameEnglish()).isEqualTo("Updated Training English");
                assertThat(foundTraining.get().getDescriptionEnglish()).isEqualTo("Updated Description in English");
                assertThat(foundTraining.get().getNameDutch()).isEqualTo("Updated Training Nederlands");
                assertThat(foundTraining.get().getDescriptionDutch()).isEqualTo("Updated Description in Dutch");
                assertThat(foundTraining.get().getNameGerman()).isEqualTo("Updated Training Deutsch");
                assertThat(foundTraining.get().getDescriptionGerman()).isEqualTo("Updated Description in German");
                assertThat(foundTraining.get().getNameFrench()).isEqualTo("Updated Formation Français");
                assertThat(foundTraining.get().getDescriptionFrench()).isEqualTo("Updated Description en Français");
                assertThat(foundTraining.get().getExamPrice()).isEqualTo(150L);
        }

        // endregion
        // region --- Getter Tests ---

        @Test
        void givenPopulatedDatabase_whenGetAllTraining_thenReturnCorrectSizeAndNames() {
                List<TrainingBannerAdminDTO> trainings = trainingService.getAllTraining();
                assertThat(trainings)
                                .hasSize(2)
                                .extracting(TrainingBannerAdminDTO::getNameEnglish,
                                                TrainingBannerAdminDTO::getExamPrice)
                                .containsExactlyInAnyOrder(
                                                tuple(TRAINING_NAME_1, 50L),
                                                tuple(TRAINING_NAME_2, null));
        }

        @Test
        void givenEmptyDatabase_whenGetAllTraining_thenReturnEmptyList() {
                trainingRepository.deleteAll();

                List<TrainingBannerAdminDTO> result = trainingService.getAllTraining();

                assertThat(result).isEmpty();
        }

        @Test
        void givenValidId_whenGetTraining_thenReturnTraining() {
                Training training = trainingRepository.findAll().get(0);
                Long id = training.getId();

                TrainingBannerAdminDTO result = trainingService.getTraining(id);

                assertThat(result)
                                .isNotNull()
                                .extracting(TrainingBannerAdminDTO::getId, TrainingBannerAdminDTO::getNameEnglish,
                                                TrainingBannerAdminDTO::getExamPrice)
                                .containsExactly(id, training.getNameEnglish(), training.getExamPrice());
        }

        @Test
        void givenUnknownId_whenGetTraining_thenThrowTrainingNotFoundException() {
                Long id = 999L;

                assertThatThrownBy(() -> trainingService.getTraining(id))
                                .isInstanceOf(TrainingNotFoundException.class)
                                .hasMessage("Cannot find training with id: " + id);
        }

        @Test
        void givenTrainingWithValidImage_whenGetTraining_thenReturnsCorrectDTO() {
                Training training = createTraining("Training Name", "Training Description", null, null, null, null,
                                null, null, 100L);
                byte[] dummyImageBytes = "dummy image content".getBytes();
                training.setBannerImage(dummyImageBytes);
                training = trainingRepository.save(training);
                Long trainingId = training.getId();

                TrainingBannerAdminDTO result = trainingService.getTraining(trainingId);

                assertThat(result.getBannerBase64())
                                .isNotNull()
                                .isEqualTo("data:image/jpeg;base64,"
                                                + Base64.getEncoder().encodeToString(dummyImageBytes));
                assertThat(result.getExamPrice()).isEqualTo(100L);
        }

        @ParameterizedTest
        @ValueSource(strings = { "en", "nl", "de", "fr" })
        void givenActiveTrainingWithLanguage_whenGetActiveTrainingForUser_thenReturnCorrectName(String lang) {
                trainingRepository.deleteAll();
                Training activeTraining = createTrainingWithLanguage(true, "Active Training",
                                "Description",
                                "Dutch Name", "Dutch Desc", "German Name", "German Desc", "French Name",
                                "French Desc", 200L);
                trainingRepository.save(activeTraining);

                List<TrainingBannerDTO> activeTrainings = trainingService.getActiveTrainingsForUser(lang, "testClient");

                assertThat(activeTrainings).hasSize(1);
                String expectedName = switch (lang) {
                        case "nl" -> activeTraining.getNameDutch();
                        case "de" -> activeTraining.getNameGerman();
                        case "fr" -> activeTraining.getNameFrench();
                        case "en" -> activeTraining.getNameEnglish();
                        default -> throw new IllegalStateException("Unexpected language: " + lang);
                };
                assertThat(activeTrainings.get(0).getName()).isEqualTo(expectedName);
                assertThat(activeTrainings.get(0).getExamPrice()).isEqualTo(200L);
        }

        @Test
        void givenNoActiveTrainings_whenGetActiveTrainingForUser_thenReturnEmptyList() {
                trainingRepository.deleteAll();

                List<TrainingBannerDTO> result = trainingService.getActiveTrainingsForUser("en", "testClient");

                assertThat(result).isEmpty();
        }

        @Test
        void givenTrainingWithMissingTranslations_whenGetActiveTrainingForUser_thenFallbackToEnglish() {
                trainingRepository.deleteAll();

                Training training = createTraining("English Name", "English Description",
                                null, null, null, null, null,
                                null, 100L);
                training.setActive(true);
                trainingRepository.save(training);

                List<TrainingBannerDTO> result = trainingService.getActiveTrainingsForUser("nl", "testClient");

                assertThat(result)
                                .hasSize(1)
                                .extracting(TrainingBannerDTO::getName, TrainingBannerDTO::getDescription,
                                                TrainingBannerDTO::getExamPrice)
                                .containsExactly(tuple("English Name", "English Description", 100L));
        }

        @Test
        void givenActiveTrainingWithValidId_whenGetActiveTrainingForUser_thenReturnCorrectDTO() {
                Training activeTraining = createTrainingWithLanguage(true, "English Name",
                                "English Description",
                                "Dutch Name", "Dutch Desc", "German Name", "German Desc", "French Name",
                                "French Desc", 200L);
                trainingRepository.save(activeTraining);
                Long trainingId = activeTraining.getId();
                String lang = "de";

                TrainingBannerDTO result = trainingService.getActiveTrainingForUser(trainingId, lang, "testClient");

                assertThat(result).isNotNull();
                assertThat(result.getName()).isEqualTo(activeTraining.getNameGerman());
                assertThat(result.getDescription()).isEqualTo(activeTraining.getDescriptionGerman());
                assertThat(result.getExamPrice()).isEqualTo(200L);
        }

        @Test
        void givenInactiveTraining_whenGetActiveTrainingForUser_thenReturnNull() {
                Training inactiveTraining = createTraining("Inactive Training",
                                "Description", null, null, null, null,
                                null, null, 0L);
                inactiveTraining.setActive(false);
                trainingRepository.save(inactiveTraining);
                Long trainingId = inactiveTraining.getId();

                TrainingBannerDTO result = trainingService.getActiveTrainingForUser(trainingId, "en", "testClient");

                assertThat(result).isNull();
        }

        // endregion
        // region --- Helper Methods ---

        private Training createTraining(String nameEnglish, String descriptionEnglish,
                        String nameDutch, String descriptionDutch,
                        String nameGerman, String descriptionGerman,
                        String nameFrench, String descriptionFrench,
                        Long examPrice) {
                return Training.builder()
                                .active(true)
                                .nameEnglish(nameEnglish)
                                .descriptionEnglish(descriptionEnglish)
                                .nameDutch(nameDutch)
                                .descriptionDutch(descriptionDutch)
                                .nameGerman(nameGerman)
                                .descriptionGerman(descriptionGerman)
                                .nameFrench(nameFrench)
                                .descriptionFrench(descriptionFrench)
                                .examPrice(examPrice)
                                .modules(List.of())
                                .build();
        }

        private Training createTrainingWithLanguage(boolean active, String nameEnglish, String descriptionEnglish,
                        String nameDutch, String descriptionDutch,
                        String nameGerman, String descriptionGerman,
                        String nameFrench, String descriptionFrench,
                        Long examPrice) {
                return Training.builder()
                                .active(active)
                                .nameEnglish(nameEnglish)
                                .descriptionEnglish(descriptionEnglish)
                                .nameDutch(nameDutch)
                                .descriptionDutch(descriptionDutch)
                                .nameGerman(nameGerman)
                                .descriptionGerman(descriptionGerman)
                                .nameFrench(nameFrench)
                                .descriptionFrench(descriptionFrench)
                                .examPrice(examPrice)
                                .modules(List.of())
                                .build();
        }

}
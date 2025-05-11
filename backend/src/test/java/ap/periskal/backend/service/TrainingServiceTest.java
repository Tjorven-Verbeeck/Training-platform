// package ap.periskal.backend.service;

// import java.io.IOException;
// import java.nio.file.Files;
// import java.nio.file.Path;
// import java.nio.file.Paths;
// import java.util.Base64;
// import java.util.HashMap;
// import java.util.List;
// import java.util.Map;
// import java.util.Optional;

// import static org.assertj.core.api.Assertions.assertThat;
// import static org.assertj.core.api.Assertions.assertThatThrownBy;
// import static org.assertj.core.api.Assertions.tuple;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.params.ParameterizedTest;
// import org.junit.jupiter.params.provider.ValueSource;
// import org.mockito.MockedStatic;
// import org.mockito.Mockito;

// import static org.mockito.Mockito.mock;
// import static org.mockito.Mockito.mockStatic;
// import static org.mockito.Mockito.when;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.test.context.ActiveProfiles;
// import org.springframework.test.context.TestConstructor;
// import org.springframework.web.multipart.MultipartFile;

// import ap.periskal.backend.dto.ComponentDTO;
// import ap.periskal.backend.dto.ModuleDTO;
// import ap.periskal.backend.dto.OptionDTO;
// import ap.periskal.backend.dto.QuestionDTO;
// import ap.periskal.backend.dto.TrainingBannerAdminDTO;
// import ap.periskal.backend.dto.TrainingBannerDTO;
// import ap.periskal.backend.dto.TrainingDTO;
// import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
// import ap.periskal.backend.exception.validation.training.DuplicateTrainingException;
// import ap.periskal.backend.exception.validation.training.InvalidTrainingDataException;
// import ap.periskal.backend.model.Training;
// import ap.periskal.backend.repository.ModuleRepository;
// import ap.periskal.backend.repository.TrainingRepository;
// import jakarta.transaction.Transactional;

// @SpringBootTest
// @ActiveProfiles("test")
// @TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
// @Transactional
// public class TrainingServiceTest {

//         private final TrainingRepository trainingRepository;
//         private final ModuleRepository moduleRepository;
//         private final TrainingService trainingService;
//         private MultipartFile mockFile;

//         private static final String TRAINING_NAME_1 = "Training 1";
//         private static final String TRAINING_DESC_1 = "Description of Training 1 in English";
//         private static final String TRAINING_NAME_2 = "Training 2";
//         private static final String TRAINING_DESC_2 = "Description of Training 2 in English";

//         public TrainingServiceTest(TrainingRepository trainingRepository, ModuleRepository moduleRepository,
//                         TrainingService trainingService) {
//                 this.trainingRepository = trainingRepository;
//                 this.moduleRepository = moduleRepository;
//                 this.trainingService = trainingService;
//         }

//         @BeforeEach
//         void setUp() {
//                 moduleRepository.deleteAll();
//                 trainingRepository.deleteAll();

//                 Training training1 = createTraining(TRAINING_NAME_1, TRAINING_DESC_1, "Training 1 Nederlands",
//                                 "Beschrijving van Training 1 in het Nederlands", "Training 1 Deutsch",
//                                 "Beschreibung von Training 1 auf Deutsch", "Formation 1 Français",
//                                 "Description de la formation 1 en français");
//                 Training training2 = createTraining(TRAINING_NAME_2, TRAINING_DESC_2, "Training 2 Nederlands",
//                                 "Beschrijving van Training 2 in het Nederlands", "Training 2 Deutsch",
//                                 "Beschreibung von Training 2 auf Deutsch", "Formation 2 Français",
//                                 "Description de la formation 2 en français");

//                 trainingRepository.saveAll(List.of(training1, training2));

//                 mockFile = Mockito.mock(MultipartFile.class);
//         }

//         // region --- Creation Tests ---

//         @Test
//         void givenValidTrainingWithoutFile_whenCreateTraining_thenTrainingIsSaved()
//                         throws Exception {
//                 TrainingDTO trainingDTO = TrainingDTO.builder()
//                                 .active(false)
//                                 .nameEnglish("New Training")
//                                 .descriptionEnglish("Description of new training")
//                                 .bannerPath("")
//                                 .build();

//                 TrainingDTO savedTraining = trainingService.createTraining(trainingDTO,
//                                 null, null);

//                 assertThat(savedTraining).isNotNull();
//                 assertThat(savedTraining.getId()).isNotNull();
//                 assertThat(savedTraining)
//                                 .extracting(TrainingDTO::getNameEnglish, TrainingDTO::getDescriptionEnglish,
//                                                 TrainingDTO::getBannerPath)
//                                 .containsExactly("New Training", "Description of new training", "");

//                 Optional<Training> foundTraining = trainingRepository.findById(savedTraining.getId());
//                 assertThat(foundTraining).isPresent();
//                 assertThat(foundTraining.get().getNameEnglish()).isEqualTo("New Training");
//         }

//         @Test
//         void givenTrainingWithModulesHavingQuestions_whenCreateTraining_thenReturnTrainingWithModulesAndQuestions()
//                         throws Exception {
//                 QuestionDTO questionDTO = QuestionDTO.builder()
//                                 .textEnglish("What is 2+2?")
//                                 .options(List.of(
//                                                 OptionDTO.builder().textEnglish("3").isCorrect(false).build(),
//                                                 OptionDTO.builder().textEnglish("4").isCorrect(true).build()))
//                                 .build();

//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .nameEnglish("Test Module")
//                                 .descriptionEnglish("Test Module Description")
//                                 .questions(List.of(questionDTO))
//                                 .build();

//                 TrainingDTO trainingDTO = TrainingDTO.builder()
//                                 .nameEnglish("New Training")
//                                 .descriptionEnglish("New Training Description")
//                                 .modules(List.of(moduleDTO))
//                                 .build();

//                 Map<String, MultipartFile> questionImages = new HashMap<>();
//                 MultipartFile questionImage = mock(MultipartFile.class);
//                 when(questionImage.getOriginalFilename()).thenReturn("question-image.jpg");
//                 when(questionImage.getBytes()).thenReturn("dummy image content".getBytes());
//                 when(questionImage.isEmpty()).thenReturn(false);
//                 questionImages.put("questionImages[0][0][en]", questionImage);

//                 TrainingDTO createdTraining = trainingService.createTraining(trainingDTO, null, questionImages);

//                 assertThat(createdTraining).isNotNull();
//                 assertThat(createdTraining.getModules()).hasSize(1);
//                 assertThat(createdTraining.getModules().get(0).getQuestions()).hasSize(1);
//                 assertThat(createdTraining.getModules().get(0).getQuestions().get(0).getTextEnglish())
//                                 .isEqualTo("What is 2+2?");
//                 assertThat(createdTraining.getModules().get(0).getQuestions().get(0).getOptions()).hasSize(2);
//                 assertThat(createdTraining.getModules().get(0).getQuestions().get(0).getOptions().get(1)
//                                 .getTextEnglish()).isEqualTo("4");

//         }

//         @Test
//         void givenValidTrainingWithFile_whenCreateTraining_thenTrainingAndBannerAreSaved()
//                         throws Exception {
//                 String expectedDir = trainingService.uploadDirBanner;
//                 String expectedExtension = "jpg";
//                 TrainingDTO trainingDTO = TrainingDTO.builder()
//                                 .active(false)
//                                 .nameEnglish("New Training")
//                                 .descriptionEnglish("Description of new training")
//                                 .build();
//                 when(mockFile.getOriginalFilename()).thenReturn("test-image.jpg");
//                 when(mockFile.getBytes()).thenReturn("dummy image content".getBytes());
//                 when(mockFile.isEmpty()).thenReturn(false);

//                 TrainingDTO result = trainingService.createTraining(trainingDTO, mockFile, null);

//                 String bannerPath = result.getBannerPath();
//                 assertThat(bannerPath)
//                                 .startsWith(expectedDir)
//                                 .endsWith("." + expectedExtension);
//                 assertThat(result)
//                                 .extracting(TrainingDTO::getNameEnglish, TrainingDTO::getDescriptionEnglish)
//                                 .containsExactly("New Training", "Description of new training");

//                 Path filePath = Paths.get(bannerPath);
//                 Files.deleteIfExists(filePath);
//         }

//         @Test
//         void givenTrainingWithValidModulesAndComponents_whenCreateTraining_thenReturnTraining()
//                         throws Exception {
//                 ComponentDTO component1 = ComponentDTO.builder().textEnglish("New Component 1").build();
//                 ComponentDTO component2 = ComponentDTO.builder().textEnglish("New Component 2").build();
//                 ModuleDTO module1 = ModuleDTO.builder()
//                                 .nameEnglish("New Module 1")
//                                 .descriptionEnglish("New Module 1 Description")
//                                 .components(List.of(component1, component2))
//                                 .build();
//                 ComponentDTO component3 = ComponentDTO.builder().textEnglish("New Component 3").build();
//                 ComponentDTO component4 = ComponentDTO.builder().textEnglish("New Component 4").build();
//                 ModuleDTO module2 = ModuleDTO.builder()
//                                 .nameEnglish("New Module 2")
//                                 .descriptionEnglish("New Module 2 Description")
//                                 .components(List.of(component3, component4))
//                                 .build();
//                 TrainingDTO trainingDTO = TrainingDTO.builder()
//                                 .active(false)
//                                 .nameEnglish("New Training")
//                                 .descriptionEnglish("Training description")
//                                 .modules(List.of(module1, module2))
//                                 .build();

//                 TrainingDTO savedTraining = trainingService.createTraining(trainingDTO,
//                                 null, null);

//                 assertThat(savedTraining).isNotNull();
//                 assertThat(savedTraining.getId()).isNotNull();
//                 assertThat(savedTraining)
//                                 .extracting(TrainingDTO::getNameEnglish, TrainingDTO::getDescriptionEnglish)
//                                 .containsExactly("New Training", "Training description");
//                 assertThat(savedTraining.getModules())
//                                 .hasSize(2)
//                                 .extracting(ModuleDTO::getNameEnglish)
//                                 .containsExactlyInAnyOrder("New Module 1", "New Module 2");
//                 assertThat(savedTraining.getModules().get(0).getComponents())
//                                 .hasSize(2)
//                                 .extracting(ComponentDTO::getTextEnglish)
//                                 .containsExactlyInAnyOrder("New Component 1", "New Component 2");
//         }

//         @Test
//         void givenInvalidTrainingDTO_whenCreateTraining_thenThrowInvalidTrainingDataException() {
//                 TrainingDTO invalidDTO = TrainingDTO.builder()
//                                 .nameEnglish("")
//                                 .descriptionEnglish("Description")
//                                 .build();

//                 assertThatThrownBy(() -> trainingService.createTraining(invalidDTO, null, null))
//                                 .isInstanceOf(InvalidTrainingDataException.class)
//                                 .hasMessage("Training name cannot be null or empty");
//         }

//         @Test
//         void givenDuplicateTrainingName_whenCreateTraining_thenThrowDuplicateTrainingException() {
//                 TrainingDTO duplicateDTO = TrainingDTO.builder()
//                                 .nameEnglish(TRAINING_NAME_1)
//                                 .descriptionEnglish("New Description")
//                                 .build();

//                 assertThatThrownBy(() -> trainingService.createTraining(duplicateDTO, null, null))
//                                 .isInstanceOf(DuplicateTrainingException.class)
//                                 .hasMessage("Training with name '" + TRAINING_NAME_1 + "' already exists");
//         }

//         // endregion
//         // region --- Update Tests ---

//         @Test
//         void givenExistingTrainingIdAndValidData_whenUpdateTraining_thenReturnUpdatedTraining() throws Exception {
//                 Training existingTraining = trainingRepository.findAll().get(0);
//                 Long id = existingTraining.getId();
//                 TrainingDTO updateDTO = TrainingDTO.builder()
//                                 .nameEnglish("Updated Training")
//                                 .descriptionEnglish("Updated Description")
//                                 .active(true)
//                                 .examDuration(180l)
//                                 .minimumExamScore(80l)
//                                 .examActive(true)
//                                 .build();

//                 TrainingDTO updatedTraining = trainingService.updateTraining(id, updateDTO, null);

//                 assertThat(updatedTraining)
//                                 .isNotNull()
//                                 .extracting(TrainingDTO::getId, TrainingDTO::getNameEnglish,
//                                                 TrainingDTO::getDescriptionEnglish, TrainingDTO::isActive,
//                                                 TrainingDTO::getExamDuration, TrainingDTO::getMinimumExamScore,
//                                                 TrainingDTO::isExamActive)
//                                 .containsExactly(id, "Updated Training", "Updated Description", true, 180l, 80l, true);
//         }

//         @Test
//         void givenNonExistingTrainingId_whenUpdateTraining_thenThrowTrainingNotFoundException() {
//                 Long invalidId = 999L;
//                 TrainingDTO updateDTO = TrainingDTO.builder()
//                                 .nameEnglish("Updated Training")
//                                 .descriptionEnglish("Updated Description")
//                                 .build();

//                 assertThatThrownBy(() -> trainingService.updateTraining(invalidId, updateDTO, null))
//                                 .isInstanceOf(TrainingNotFoundException.class)
//                                 .hasMessage("Training not found with ID: " + invalidId);
//         }

//         @Test
//         void givenDuplicateNameOnUpdate_whenUpdateTraining_thenThrowDuplicateTrainingException() throws Exception {
//                 List<Training> trainings = trainingRepository.findAll();
//                 Training trainingToUpdate = trainings.get(0);
//                 String existingName = trainings.get(1).getNameEnglish();
//                 TrainingDTO updateDTO = TrainingDTO.builder()
//                                 .nameEnglish(existingName)
//                                 .descriptionEnglish("Updated Description")
//                                 .build();

//                 assertThatThrownBy(() -> trainingService.updateTraining(trainingToUpdate.getId(), updateDTO, null))
//                                 .isInstanceOf(DuplicateTrainingException.class)
//                                 .hasMessage("Training with name '" + existingName + "' already exists");
//         }

//         @Test
//         void givenExistingTrainingIdAndValidData_whenUpdateTrainingWithMultipleLanguages_thenReturnUpdatedTraining()
//                         throws Exception {
//                 Training existingTraining = trainingRepository.findAll().get(0);
//                 Long id = existingTraining.getId();

//                 TrainingDTO updateDTO = TrainingDTO.builder()
//                                 .nameEnglish("Updated Training English")
//                                 .descriptionEnglish("Updated Description in English")
//                                 .nameDutch("Updated Training Nederlands")
//                                 .descriptionDutch("Updated Description in Dutch")
//                                 .nameGerman("Updated Training Deutsch")
//                                 .descriptionGerman("Updated Description in German")
//                                 .nameFrench("Updated Formation Français")
//                                 .descriptionFrench("Updated Description en Français")
//                                 .active(true) // Set as active for example
//                                 .build();

//                 TrainingDTO updatedTraining = trainingService.updateTraining(id, updateDTO, null);

//                 assertThat(updatedTraining)
//                                 .isNotNull()
//                                 .extracting(TrainingDTO::getId, TrainingDTO::getNameEnglish,
//                                                 TrainingDTO::getDescriptionEnglish,
//                                                 TrainingDTO::getNameDutch, TrainingDTO::getDescriptionDutch,
//                                                 TrainingDTO::getNameGerman, TrainingDTO::getDescriptionGerman,
//                                                 TrainingDTO::getNameFrench, TrainingDTO::getDescriptionFrench)
//                                 .containsExactly(id,
//                                                 "Updated Training English", "Updated Description in English",
//                                                 "Updated Training Nederlands", "Updated Description in Dutch",
//                                                 "Updated Training Deutsch", "Updated Description in German",
//                                                 "Updated Formation Français", "Updated Description en Français");

//                 Optional<Training> foundTraining = trainingRepository.findById(id);
//                 assertThat(foundTraining).isPresent();
//                 assertThat(foundTraining.get().getNameEnglish()).isEqualTo("Updated Training English");
//                 assertThat(foundTraining.get().getDescriptionEnglish()).isEqualTo("Updated Description in English");
//                 assertThat(foundTraining.get().getNameDutch()).isEqualTo("Updated Training Nederlands");
//                 assertThat(foundTraining.get().getDescriptionDutch()).isEqualTo("Updated Description in Dutch");
//                 assertThat(foundTraining.get().getNameGerman()).isEqualTo("Updated Training Deutsch");
//                 assertThat(foundTraining.get().getDescriptionGerman()).isEqualTo("Updated Description in German");
//                 assertThat(foundTraining.get().getNameFrench()).isEqualTo("Updated Formation Français");
//                 assertThat(foundTraining.get().getDescriptionFrench()).isEqualTo("Updated Description en Français");
//         }

//         // endregion
//         // region --- Getter Tests ---

//         @Test
//         void givenPopulatedDatabase_whenGetAllTraining_thenReturnCorrectSizeAndNames() {
//                 List<TrainingBannerAdminDTO> trainings = trainingService.getAllTraining();

//                 assertThat(trainings)
//                                 .hasSize(2)
//                                 .extracting(TrainingBannerAdminDTO::getNameEnglish)
//                                 .containsExactlyInAnyOrder(TRAINING_NAME_1, TRAINING_NAME_2);
//         }

//         @Test
//         void givenEmptyDatabase_whenGetAllTraining_thenThrowTrainingNotFoundException() {
//                 trainingRepository.deleteAll();

//                 List<TrainingBannerAdminDTO> result = trainingService.getAllTraining();

//                 assertThat(result).isEmpty();
//         }

//         @Test
//         void givenValidId_whenGetTraining_thenReturnTraining() {
//                 Training training = trainingRepository.findAll().get(0);
//                 Long id = training.getId();

//                 TrainingBannerAdminDTO result = trainingService.getTraining(id);

//                 assertThat(result)
//                                 .isNotNull()
//                                 .extracting(TrainingBannerAdminDTO::getId, TrainingBannerAdminDTO::getNameEnglish)
//                                 .containsExactly(id, training.getNameEnglish());
//         }

//         @Test
//         void givenUnknownId_whenGetTraining_thenThrowTrainingNotFoundException() {
//                 Long id = 999L;

//                 assertThatThrownBy(() -> trainingService.getTraining(id))
//                                 .isInstanceOf(TrainingNotFoundException.class)
//                                 .hasMessage("Cannot find training with id: " + id);
//         }

//         @Test
//         void givenTrainingWithValidImage_whenGetTraining_thenReturnsCorrectDTO() throws IOException {
//                 String validImagePath = "uploads/test-banner.jpg";
//                 Training training = createTraining("Training Name", "Training Description", null, null, null, null,
//                                 null, null);
//                 training.setBannerPath(validImagePath);
//                 training = trainingRepository.save(training);
//                 Long trainingId = training.getId();

//                 byte[] dummyImageBytes = "dummy image content".getBytes();
//                 try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
//                         mockedFiles.when(() -> Files.readAllBytes(Paths.get(validImagePath)))
//                                         .thenReturn(dummyImageBytes);

//                         TrainingBannerAdminDTO result = trainingService.getTraining(trainingId);

//                         assertThat(result.getBannerBase64())
//                                         .isNotNull()
//                                         .startsWith("data:image/jpeg;base64,");

//                         String expectedBase64Content = "data:image/jpeg;base64,"
//                                         + Base64.getEncoder().encodeToString(dummyImageBytes);
//                         assertThat(result.getBannerBase64()).isEqualTo(expectedBase64Content);
//                 }
//         }

//         @ParameterizedTest
//         @ValueSource(strings = { "en", "nl", "de", "fr" })
//         void givenActiveTrainingWithLanguage_whenGetActiveTrainingForUser_thenReturnCorrectName(String lang) {
//                 trainingRepository.deleteAll();
//                 Training activeTraining = createTrainingWithLanguage(true, "Active Training",
//                                 "Description",
//                                 "Dutch Name", "Dutch Desc", "German Name", "German Desc", "French Name",
//                                 "French Desc");
//                 trainingRepository.save(activeTraining);

//                 List<TrainingBannerDTO> activeTrainings = trainingService.getActiveTrainingsForUser(lang, "testClient");

//                 assertThat(activeTrainings).hasSize(1);
//                 String expectedName = switch (lang) {
//                         case "nl" -> activeTraining.getNameDutch();
//                         case "de" -> activeTraining.getNameGerman();
//                         case "fr" -> activeTraining.getNameFrench();
//                         case "en" -> activeTraining.getNameEnglish();
//                         default -> throw new IllegalStateException("Unexpected language: " + lang);
//                 };
//                 assertThat(activeTrainings.get(0).getName()).isEqualTo(expectedName);
//         }

//         @Test
//         void givenNoActiveTrainings_whenGetActiveTrainingForUser_thenThrowTrainingNotFoundException() {
//                 trainingRepository.deleteAll();

//                 List<TrainingBannerDTO> result = trainingService.getActiveTrainingsForUser("en", "testClient");

//                 assertThat(result).isEmpty();
//         }

//         @Test
//         void givenTrainingWithMissingTranslations_whenGetActiveTrainingForUser_thenFallbackToEnglish() {
//                 Training training = createTraining("English Name", "English Description",
//                                 null, null, null, null, null,
//                                 null);
//                 training.setActive(true);
//                 trainingRepository.save(training);

//                 List<TrainingBannerDTO> result = trainingService.getActiveTrainingsForUser("nl", "testClient");

//                 assertThat(result)
//                                 .hasSize(1)
//                                 .extracting(TrainingBannerDTO::getName, TrainingBannerDTO::getDescription)
//                                 .containsExactly(tuple("English Name", "English Description"));
//         }

//         @Test
//         void givenActiveTrainingWithValidId_whenGetActiveTrainingForUser_thenReturnCorrectDTO() {

//                 Training activeTraining = createTrainingWithLanguage(true, "English Name",
//                                 "English Description",
//                                 "Dutch Name", "Dutch Desc", "German Name", "German Desc", "French Name",
//                                 "French Desc");
//                 trainingRepository.save(activeTraining);
//                 Long trainingId = activeTraining.getId();
//                 String lang = "de";

//                 TrainingBannerDTO result = trainingService.getActiveTrainingForUser(trainingId, lang, "testClient");

//                 assertThat(result).isNotNull();
//                 assertThat(result.getName()).isEqualTo(activeTraining.getNameGerman());
//                 assertThat(result.getDescription()).isEqualTo(activeTraining.getDescriptionGerman());
//         }

//         @Test
//         void givenInactiveTraining_whenGetActiveTrainingForUser_thenReturnNull() {

//                 Training inactiveTraining = createTraining("Inactive Training",
//                                 "Description", null, null, null, null,
//                                 null, null);
//                 inactiveTraining.setActive(false);
//                 trainingRepository.save(inactiveTraining);
//                 Long trainingId = inactiveTraining.getId();

//                 TrainingBannerDTO result = trainingService.getActiveTrainingForUser(trainingId, "en", "testClient");

//                 assertThat(result).isNull();
//         }

//         // endregion
//         // region --- Helper Methods ---

//         private Training createTraining(String nameEnglish, String descriptionEnglish,
//                         String nameDutch, String descriptionDutch,
//                         String nameGerman, String descriptionGerman,
//                         String nameFrench, String descriptionFrench) {
//                 return new Training(null, false, nameEnglish, descriptionEnglish, "",
//                                 nameDutch, descriptionDutch, nameGerman, descriptionGerman, nameFrench,
//                                 descriptionFrench, null, null, null, false, null);
//         }

//         private Training createTrainingWithLanguage(boolean active, String nameEnglish, String descriptionEnglish,
//                         String nameDutch, String descriptionDutch,
//                         String nameGerman, String descriptionGerman,
//                         String nameFrench, String descriptionFrench) {
//                 return new Training(null, active, nameEnglish, descriptionEnglish, "",
//                                 nameDutch, descriptionDutch, nameGerman, descriptionGerman, nameFrench,
//                                 descriptionFrench, null, null, null, false, null);
//         }
// }

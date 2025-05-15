// package ap.periskal.backend.service;

// import java.io.IOException;
// import java.util.ArrayList;
// import java.util.Arrays;
// import java.util.HashMap;
// import java.util.List;
// import java.util.Map;
// import java.util.Optional;
// import java.util.stream.Collectors;

// import static org.assertj.core.api.Assertions.assertThat;
// import static org.assertj.core.api.Assertions.assertThatThrownBy;
// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import static org.junit.jupiter.api.Assertions.assertThrows;
// import static org.junit.jupiter.api.Assertions.assertTrue;
// import static org.junit.jupiter.api.Assertions.fail;
// import static org.mockito.Mockito.verify;
// import static org.mockito.Mockito.when;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.params.ParameterizedTest;
// import org.junit.jupiter.params.provider.ValueSource;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.mock.web.MockMultipartFile;
// import org.springframework.test.context.ActiveProfiles;
// import org.springframework.test.context.TestConstructor;
// import org.springframework.web.multipart.MultipartFile;

// import ap.periskal.backend.dto.ActiveModuleDTO;
// import ap.periskal.backend.dto.ComponentDTO;
// import ap.periskal.backend.dto.ModuleDTO;
// import ap.periskal.backend.dto.ModuleDTO.ModuleDTOBuilder;
// import ap.periskal.backend.dto.OptionDTO;
// import ap.periskal.backend.dto.QuestionDTO;
// import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
// import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
// import ap.periskal.backend.exception.validation.module.InvalidModuleDataException;
// import ap.periskal.backend.model.Module;
// import ap.periskal.backend.model.Option;
// import ap.periskal.backend.model.Question;
// import ap.periskal.backend.model.Training;
// import ap.periskal.backend.repository.ModuleRepository;
// import ap.periskal.backend.repository.TrainingRepository;
// import jakarta.transaction.Transactional;

// @SpringBootTest
// @ActiveProfiles("test")
// @TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
// @Transactional
// public class ModuleServiceTest {

//         private final ModuleRepository moduleRepository;
//         private final TrainingRepository trainingRepository;
//         private final ModuleService moduleService;

//         private Training training1;
//         private Training training2;

//         private static final String TRAINING_NAME_1 = "Training 1";
//         private static final String TRAINING_DESC_1 = "Description for Training 1";
//         private static final String TRAINING_NAME_2 = "Training 2";
//         private static final String TRAINING_DESC_2 = "Description for Training 2";

//         public ModuleServiceTest(ModuleRepository moduleRepository, TrainingRepository trainingRepository,
//                         ModuleService moduleService) {
//                 this.moduleRepository = moduleRepository;
//                 this.trainingRepository = trainingRepository;
//                 this.moduleService = moduleService;
//         }

//         @BeforeEach
//         void setUp() {
//                 moduleRepository.deleteAll();
//                 trainingRepository.deleteAll();

//                 training1 = createTraining(TRAINING_NAME_1, TRAINING_DESC_1);
//                 training2 = createTraining(TRAINING_NAME_2, TRAINING_DESC_2);

//                 training1 = trainingRepository.save(training1);
//                 training2 = trainingRepository.save(training2);

//                 moduleRepository.saveAll(List.of(
//                                 createModule("Module 1", "Description of Module 1", training1),
//                                 createModule("Module 2", "Description of Module 2", training1),
//                                 createModule("Module 3", "Description of Module 3", training2)));
//         }

//         // region --- Creation Tests ---

//         @Test
//         void givenValidModuleData_whenCreateModule_thenReturnCreatedModule() throws Exception {
//                 ModuleDTO dto = ModuleDTO.builder()
//                                 .active(true)
//                                 .nameEnglish("Mod A")
//                                 .descriptionEnglish("Desc A")
//                                 .trainingID(training1.getId())
//                                 .build();

//                 ModuleDTO created = moduleService.createModule(dto, null);

//                 assertThat(created.getId()).isNotNull();
//                 assertThat(created.getNameEnglish()).isEqualTo("Mod A");
//                 assertThat(created.getDescriptionEnglish()).isEqualTo("Desc A");
//                 assertThat(created.isActive()).isTrue();
//         }

//         @Test
//         void givenNullTrainingId_whenCreateModule_thenThrowTrainingNotFoundException() {
//                 ModuleDTO dto = ModuleDTO.builder()
//                                 .nameEnglish("Mod X")
//                                 .descriptionEnglish("Desc X")
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.createModule(dto, null))
//                                 .isInstanceOf(TrainingNotFoundException.class)
//                                 .hasMessage("Training ID cannot be null");
//         }

//         @Test
//         void givenModuleWithComponents_whenCreateModule_thenReturnModuleWithComponents() throws Exception {
//                 ComponentDTO componentDTO = ComponentDTO.builder()
//                                 .textEnglish("Component 1")
//                                 .active(true)
//                                 .build();
//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .active(false)
//                                 .nameEnglish("New Module")
//                                 .descriptionEnglish("New Module Description")
//                                 .trainingID(training1.getId())
//                                 .components(List.of(componentDTO))
//                                 .build();

//                 ModuleDTO createdModule = moduleService.createModule(moduleDTO, null);

//                 assertThat(createdModule).isNotNull();
//                 assertThat(createdModule.getComponents()).hasSize(1);
//                 assertThat(createdModule.getComponents().get(0).getTextEnglish()).isEqualTo("Component 1");
//                 assertThat(createdModule.getComponents().get(0).isActive()).isTrue();
//         }

//         @Test
//         void givenModuleWithQuestionsAndOptions_whenCreateModule_thenReturnModuleWithQuestionsAndOptions()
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
//                                 .trainingID(training1.getId())
//                                 .questions(List.of(questionDTO))
//                                 .build();

//                 ModuleDTO createdModule = moduleService.createModule(moduleDTO, null);

//                 assertThat(createdModule).isNotNull();
//                 assertThat(createdModule.getQuestions()).hasSize(1);
//                 assertThat(createdModule.getQuestions().get(0).getTextEnglish()).isEqualTo("What is 2+2?");
//                 assertThat(createdModule.getQuestions().get(0).getOptions()).hasSize(2);
//                 assertThat(createdModule.getQuestions().get(0).getOptions().get(0).getTextEnglish()).isEqualTo("3");
//                 assertThat(createdModule.getQuestions().get(0).getOptions().get(1).getTextEnglish()).isEqualTo("4");
//                 assertThat(createdModule.getQuestions().get(0).getOptions().get(1).getIsCorrect()).isTrue();
//         }

//         @Test
//         void givenModuleWithQuestionMissingEnglishText_whenCreateModule_thenThrowInvalidModuleDataException() {
//                 QuestionDTO questionDTO = QuestionDTO.builder()
//                                 .textEnglish("")
//                                 .options(List.of(
//                                                 OptionDTO.builder().textEnglish("3").isCorrect(false).build(),
//                                                 OptionDTO.builder().textEnglish("4").isCorrect(true).build()))
//                                 .build();
//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .nameEnglish("Test Module")
//                                 .descriptionEnglish("Test Module Description")
//                                 .trainingID(training1.getId())
//                                 .questions(List.of(questionDTO))
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.createModule(moduleDTO, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage("English question text cannot be empty");
//         }

//         @Test
//         void givenModuleWithOptionMissingEnglishText_whenCreateModule_thenThrowInvalidModuleDataException() {
//                 QuestionDTO questionDTO = QuestionDTO.builder()
//                                 .textEnglish("What is 2+2?")
//                                 .options(List.of(
//                                                 OptionDTO.builder().textEnglish("").isCorrect(false).build(),
//                                                 OptionDTO.builder().textEnglish("4").isCorrect(true).build()))
//                                 .build();
//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .nameEnglish("Test Module")
//                                 .descriptionEnglish("Test Module Description")
//                                 .trainingID(training1.getId())
//                                 .questions(List.of(questionDTO))
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.createModule(moduleDTO, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage("English option text cannot be empty");
//         }

//         @Test
//         void givenNonExistingTrainingId_whenCreateModule_thenThrowTrainingNotFoundException() {
//                 ModuleDTO dto = ModuleDTO.builder()
//                                 .nameEnglish("Mod Y")
//                                 .descriptionEnglish("Desc Y")
//                                 .trainingID(999L)
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.createModule(dto, null))
//                                 .isInstanceOf(TrainingNotFoundException.class)
//                                 .hasMessageContaining("Training not found with ID: 999");
//         }

//         @ParameterizedTest
//         @ValueSource(strings = { "", "  " })
//         void invalidEnglishName_whenCreateModule_thenThrowInvalidModuleDataException(String name) {
//                 ModuleDTO dto = ModuleDTO.builder()
//                                 .nameEnglish(name)
//                                 .descriptionEnglish("Desc")
//                                 .trainingID(training1.getId())
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.createModule(dto, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage("English module name cannot be empty");
//         }

//         @ParameterizedTest
//         @ValueSource(strings = { "", "  " })
//         void invalidEnglishDescription_whenCreateModule_thenThrowInvalidModuleDataException(String desc) {
//                 ModuleDTO dto = ModuleDTO.builder()
//                                 .nameEnglish("Name")
//                                 .descriptionEnglish(desc)
//                                 .trainingID(training1.getId())
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.createModule(dto, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage("English module description cannot be empty");
//         }

//         @ParameterizedTest
//         @ValueSource(strings = { "nl", "de", "fr" })
//         void invalidLocalizedNameDesc_whenCreateModule_thenThrowInvalidModuleDataException(String lang) {
//                 ModuleDTOBuilder builder = ModuleDTO.builder()
//                                 .nameEnglish("Name")
//                                 .descriptionEnglish("Desc")
//                                 .trainingID(training1.getId());

//                 switch (lang) {
//                         case "nl":
//                                 builder.nameDutch("OnlyName");
//                                 break;
//                         case "de":
//                                 builder.nameGerman("OnlyName");
//                                 break;
//                         default:
//                                 builder.nameFrench("OnlyName");
//                                 break;
//                 }
//                 ModuleDTO dto = builder.build();

//                 assertThatThrownBy(() -> moduleService.createModule(dto, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessageStartingWith("Both name and description must be filled or both empty");
//         }

//         @Test
//         void givenComponents_whenCreateModule_thenPersistComponents() throws Exception {
//                 ComponentDTO comp = ComponentDTO.builder()
//                                 .textEnglish("Comp1")
//                                 .active(false)
//                                 .build();
//                 ModuleDTO dto = ModuleDTO.builder()
//                                 .nameEnglish("M")
//                                 .descriptionEnglish("D")
//                                 .trainingID(training1.getId())
//                                 .components(List.of(comp))
//                                 .build();

//                 ModuleDTO created = moduleService.createModule(dto, null);
//                 assertThat(created.getComponents()).hasSize(1);
//                 assertThat(created.getComponents().get(0).getTextEnglish()).isEqualTo("Comp1");
//         }

//         @Test
//         void givenQuestionsAndOptions_whenCreateModule_thenPersistAll() throws Exception {
//                 QuestionDTO q = QuestionDTO.builder()
//                                 .textEnglish("Q?")
//                                 .options(List.of(
//                                                 OptionDTO.builder().textEnglish("A1").isCorrect(false).build(),
//                                                 OptionDTO.builder().textEnglish("A2").isCorrect(true).build()))
//                                 .build();
//                 ModuleDTO dto = ModuleDTO.builder()
//                                 .nameEnglish("M")
//                                 .descriptionEnglish("D")
//                                 .trainingID(training1.getId())
//                                 .questions(List.of(q))
//                                 .build();

//                 ModuleDTO created = moduleService.createModule(dto, null);
//                 assertThat(created.getQuestions()).hasSize(1);
//                 assertThat(created.getQuestions().get(0).getOptions()).hasSize(2);
//         }

//         @Test
//         void givenQuestionWithoutEnglishText_whenCreateModule_thenThrowInvalidModuleDataException() {
//                 QuestionDTO q = QuestionDTO.builder().textEnglish("").build();
//                 ModuleDTO dto = ModuleDTO.builder()
//                                 .nameEnglish("M")
//                                 .descriptionEnglish("D")
//                                 .trainingID(training1.getId())
//                                 .questions(List.of(q))
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.createModule(dto, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage("English question text cannot be empty");
//         }

//         @Test
//         void givenOptionWithoutEnglishText_whenCreateModule_thenThrowInvalidModuleDataException() {
//                 QuestionDTO q = QuestionDTO.builder()
//                                 .textEnglish("Q?")
//                                 .options(List.of(OptionDTO.builder().textEnglish("").build()))
//                                 .build();
//                 ModuleDTO dto = ModuleDTO.builder()
//                                 .nameEnglish("M")
//                                 .descriptionEnglish("D")
//                                 .trainingID(training1.getId())
//                                 .questions(List.of(q))
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.createModule(dto, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage("English option text cannot be empty");
//         }

//         @ParameterizedTest
//         @ValueSource(strings = { "Dutch", "German", "French" })
//         void givenInvalidLanguageData_whenCreateModule_thenThrowInvalidModuleDataException(String language) {
//                 ModuleDTO moduleDTO1 = createModuleWithInvalidLanguageData(language, true);
//                 ModuleDTO moduleDTO2 = createModuleWithInvalidLanguageData(language, false);
//                 String expectedMessage = "Both name and description must be filled or both empty for " + language;

//                 assertThatThrownBy(() -> moduleService.createModule(moduleDTO1, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage(expectedMessage);

//                 assertThatThrownBy(() -> moduleService.createModule(moduleDTO2, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage(expectedMessage);
//         }

//         @Test
//         void givenModuleWithAllFieldsFilled_whenCreateModule_thenReturnFullyPopulatedModule() throws Exception {
//                 ComponentDTO component = ComponentDTO.builder()
//                                 .textEnglish("Component 1")
//                                 .active(true)
//                                 .build();

//                 QuestionDTO question = QuestionDTO.builder()
//                                 .textEnglish("Sample Question")
//                                 .options(List.of(
//                                                 OptionDTO.builder().textEnglish("Option 1").isCorrect(false).build(),
//                                                 OptionDTO.builder().textEnglish("Option 2").isCorrect(true).build()))
//                                 .build();

//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .active(true)
//                                 .nameEnglish("Complex Module")
//                                 .descriptionEnglish("Full Data Test")
//                                 .nameDutch("Module NL")
//                                 .descriptionDutch("Omschrijving NL")
//                                 .nameFrench("Module FR")
//                                 .descriptionFrench("Description FR")
//                                 .nameGerman("Modul DE")
//                                 .descriptionGerman("Beschreibung DE")
//                                 .trainingID(training1.getId())
//                                 .components(List.of(component))
//                                 .questions(List.of(question))
//                                 .build();

//                 ModuleDTO createdModule = moduleService.createModule(moduleDTO, null);

//                 assertThat(createdModule.getComponents()).hasSize(1);
//                 assertThat(createdModule.getQuestions()).hasSize(1);
//                 assertThat(createdModule.getNameDutch()).isEqualTo("Module NL");
//                 assertThat(createdModule.isActive()).isTrue();
//         }

//         // endregion
//         // region --- Update Tests ---

//         @Test
//         void givenExistingModuleIdAndValidData_whenUpdateModule_thenReturnUpdatedModule() throws Exception {
//                 Module existingModule = moduleRepository.findAll().get(0);
//                 ModuleDTO updateDTO = ModuleDTO.builder()
//                                 .id(existingModule.getId())
//                                 .active(true)
//                                 .nameEnglish("Updated Module")
//                                 .descriptionEnglish("Updated Description")
//                                 .questionAmount(20l)
//                                 .trainingID(existingModule.getTraining().getId())
//                                 .build();

//                 ModuleDTO updatedModule = moduleService.updateModule(updateDTO, null);

//                 assertThat(updatedModule).isNotNull();
//                 assertThat(updatedModule.getId()).isEqualTo(existingModule.getId());
//                 assertThat(updatedModule.getNameEnglish()).isEqualTo("Updated Module");
//                 assertThat(updatedModule.getDescriptionEnglish()).isEqualTo("Updated Description");
//                 assertThat(updatedModule.isActive()).isTrue();
//                 Module savedModule = moduleRepository.findById(existingModule.getId()).orElseThrow();
//                 assertThat(savedModule.getNameEnglish()).isEqualTo("Updated Module");
//                 assertThat(savedModule.getDescriptionEnglish()).isEqualTo("Updated Description");
//                 assertThat(savedModule.getActive()).isTrue();
//         }

//         @Test
//         void givenInvalidEnglishName_whenUpdateModule_thenThrowInvalidModuleDataException() {
//                 Module existingModule = moduleRepository.findAll().get(0);
//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .id(existingModule.getId())
//                                 .nameEnglish("")
//                                 .descriptionEnglish("New Module Description")
//                                 .trainingID(training1.getId())
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.updateModule(moduleDTO, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage("English module name cannot be empty");
//         }

//         @Test
//         void givenInvalidEnglishDescription_whenUpdateModule_thenThrowInvalidModuleDataException() {
//                 Module existingModule = moduleRepository.findAll().get(0);
//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .id(existingModule.getId())
//                                 .nameEnglish("New Module")
//                                 .descriptionEnglish("")
//                                 .trainingID(training1.getId())
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.updateModule(moduleDTO, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage("English module description cannot be empty");
//         }

//         @ParameterizedTest
//         @ValueSource(strings = { "Dutch", "German", "French" })
//         void givenInvalidLanguageData_whenUpdateModule_thenThrowInvalidModuleDataException(String language) {
//                 Module existingModule = moduleRepository.findAll().get(0);
//                 ModuleDTO moduleDTO1 = createModuleWithInvalidLanguageDataForUpdate(existingModule.getId(),
//                                 language,
//                                 true);
//                 ModuleDTO moduleDTO2 = createModuleWithInvalidLanguageDataForUpdate(existingModule.getId(),
//                                 language,
//                                 false);
//                 String expectedMessage = "Both name and description must be filled or both empty for " + language;

//                 assertThatThrownBy(() -> moduleService.updateModule(moduleDTO1, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage(expectedMessage);

//                 assertThatThrownBy(() -> moduleService.updateModule(moduleDTO2, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage(expectedMessage);
//         }

//         @Test
//         void givenInvalidQuestionData_whenUpdateModule_thenThrowInvalidQuestionDataException() {
//                 Module existingModule = moduleRepository.findAll().get(0);
//                 existingModule.setNameEnglish("Updated Module");
//                 existingModule.setDescriptionEnglish("Updated Description");

//                 List<QuestionDTO> invalidQuestions = Arrays.asList(
//                                 QuestionDTO.builder()
//                                                 .id(1L)
//                                                 .textEnglish("") // Invalid question text
//                                                 .options(new ArrayList<>())
//                                                 .build());

//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .id(existingModule.getId())
//                                 .nameEnglish(existingModule.getNameEnglish())
//                                 .descriptionEnglish(existingModule.getDescriptionEnglish())
//                                 .questions(invalidQuestions)
//                                 .build();

//                 assertThatThrownBy(() -> moduleService.updateModule(moduleDTO, null))
//                                 .isInstanceOf(InvalidModuleDataException.class)
//                                 .hasMessage("English question text cannot be empty");
//         }

//         @Test
//         void givenValidModule_whenUpdateModuleName_thenModuleNameIsUpdated() throws Exception {
//                 Module existingModule = moduleRepository.findAll().get(0);

//                 ModuleDTO updatedDTO = ModuleDTO.builder()
//                                 .id(existingModule.getId())
//                                 .nameEnglish("Updated Name")
//                                 .descriptionEnglish(existingModule.getDescriptionEnglish())
//                                 .nameGerman(existingModule.getNameGerman())
//                                 .descriptionGerman(existingModule.getDescriptionGerman())
//                                 .nameFrench(existingModule.getNameFrench())
//                                 .descriptionFrench(existingModule.getDescriptionFrench())
//                                 .nameDutch(existingModule.getNameDutch())
//                                 .descriptionDutch(existingModule.getDescriptionDutch())
//                                 .questionAmount(existingModule.getQuestionAmount())
//                                 .active(existingModule.getActive())
//                                 .questions(existingModule.getQuestions().stream().map(q -> QuestionDTO.builder()
//                                                 .id(q.getId())
//                                                 .textEnglish(q.getTextEnglish())
//                                                 .textGerman(q.getTextGerman())
//                                                 .textFrench(q.getTextFrench())
//                                                 .textDutch(q.getTextDutch())
//                                                 .options(q.getOptions().stream().map(o -> OptionDTO.builder()
//                                                                 .id(o.getId())
//                                                                 .textEnglish(o.getTextEnglish())
//                                                                 .textGerman(o.getTextGerman())
//                                                                 .textFrench(o.getTextFrench())
//                                                                 .textDutch(o.getTextDutch())
//                                                                 .isCorrect(o.getIsCorrect())
//                                                                 .build()).collect(Collectors.toList()))
//                                                 .build()).collect(Collectors.toList()))
//                                 .build();

//                 ModuleDTO result = moduleService.updateModule(updatedDTO, null);
//                 assertThat(result.getNameEnglish()).isEqualTo("Updated Name");
//         }

//         @Test
//         void givenExistingModuleWithQuestion_whenUpdateQuestionText_thenQuestionTextIsUpdated() throws Exception {
//                 Training training = createTraining("Training 1", "Description of Training 1");
//                 training = trainingRepository.save(training);

//                 Module module = createModule("Module 1", "Description of Module 1",
//                                 training);
//                 module = moduleRepository.save(module);

//                 Question question = Question.builder()
//                                 .textEnglish("Original English Question")
//                                 .textGerman("Original German Question")
//                                 .textFrench("Original French Question")
//                                 .textDutch("Original Dutch Question")
//                                 .module(module)
//                                 .build();

//                 List<Question> questions = new ArrayList<>();
//                 questions.add(question);
//                 module.setQuestions(questions);

//                 moduleRepository.save(module);

//                 QuestionDTO updatedQuestionDTO = new QuestionDTO();
//                 updatedQuestionDTO.setId(question.getId());
//                 updatedQuestionDTO.setTextEnglish("Updated English Question Text");

//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .id(module.getId())
//                                 .nameEnglish("Updated Module Name")
//                                 .descriptionEnglish("Updated Module descriopton")
//                                 .questions(List.of(updatedQuestionDTO))
//                                 .build();

//                 ModuleDTO updatedModule = moduleService.updateModule(moduleDTO, null);

//                 assertNotNull(updatedModule);
//                 assertNotNull(updatedModule.getQuestions());
//                 assertEquals(1, updatedModule.getQuestions().size());
//                 assertEquals("Updated English Question Text",
//                                 updatedModule.getQuestions().get(0).getTextEnglish());

//                 Module savedModule = moduleRepository.findById(updatedModule.getId()).orElseThrow();
//                 Question savedQuestion = savedModule.getQuestions().get(0);
//                 assertEquals("Updated English Question Text",
//                                 savedQuestion.getTextEnglish());
//         }

//         @Test
//         void givenQuestionImages_whenUpdateModule_thenImagesAreUpdatedCorrectly() throws Exception {
//                 byte[] enBytes = "EnglishImage".getBytes();
//                 byte[] deBytes = "GermanImage".getBytes();
//                 byte[] frBytes = "FrenchImage".getBytes();
//                 byte[] nlBytes = "DutchImage".getBytes();

//                 MultipartFile enFile = new MockMultipartFile("en", "en.png", "image/png", enBytes);
//                 MultipartFile deFile = new MockMultipartFile("de", "de.png", "image/png", deBytes);
//                 MultipartFile frFile = new MockMultipartFile("fr", "fr.png", "image/png", frBytes);
//                 MultipartFile nlFile = new MockMultipartFile("nl", "nl.png", "image/png", nlBytes);

//                 QuestionDTO questionDTO = QuestionDTO.builder()
//                                 .textEnglish("What is 5+5?")
//                                 .options(List.of(OptionDTO.builder().textEnglish("10").isCorrect(true).build()))
//                                 .build();

//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .nameEnglish("Image Module")
//                                 .descriptionEnglish("Image Test")
//                                 .trainingID(training1.getId())
//                                 .questions(List.of(questionDTO))
//                                 .build();

//                 Map<String, MultipartFile> questionImages = new HashMap<>();
//                 String baseKey = "questionImages[0][0]";
//                 questionImages.put(baseKey + "[en]", enFile);
//                 questionImages.put(baseKey + "[de]", deFile);
//                 questionImages.put(baseKey + "[fr]", frFile);
//                 questionImages.put(baseKey + "[nl]", nlFile);

//                 ModuleDTO created = moduleService.createModule(moduleDTO, questionImages);
//                 QuestionDTO q = created.getQuestions().get(0);

//                 Byte[] actualEnglish = q.getPictureEnglish();
//                 byte[] actualEnglishBytes = new byte[actualEnglish.length];
//                 for (int i = 0; i < actualEnglish.length; i++) {
//                         actualEnglishBytes[i] = actualEnglish[i];
//                 }

//                 Byte[] actualGerman = q.getPictureGerman();
//                 byte[] actualGermanBytes = new byte[actualGerman.length];
//                 for (int i = 0; i < actualGerman.length; i++) {
//                         actualGermanBytes[i] = actualGerman[i];
//                 }

//                 Byte[] actualFrench = q.getPictureFrench();
//                 byte[] actualFrenchBytes = new byte[actualFrench.length];
//                 for (int i = 0; i < actualFrench.length; i++) {
//                         actualFrenchBytes[i] = actualFrench[i];
//                 }

//                 Byte[] actualDutch = q.getPictureDutch();
//                 byte[] actualDutchBytes = new byte[actualDutch.length];
//                 for (int i = 0; i < actualDutch.length; i++) {
//                         actualDutchBytes[i] = actualDutch[i];
//                 }

//                 assertTrue(Arrays.equals(enBytes, actualEnglishBytes));
//                 assertTrue(Arrays.equals(deBytes, actualGermanBytes));
//                 assertTrue(Arrays.equals(frBytes, actualFrenchBytes));
//                 assertTrue(Arrays.equals(nlBytes, actualDutchBytes));
//         }

//         @Test
//         void givenUpdatedOptions_whenUpdateModule_thenOptionsAreUpdatedCorrectly() throws Exception {
//                 Training training = createTraining("Training with Options", "Training Desc");
//                 training = trainingRepository.save(training);

//                 Module module = createModule("Option Module", "With question", training);
//                 module = moduleRepository.save(module);

//                 Question question = Question.builder()
//                                 .textEnglish("Original Q")
//                                 .module(module)
//                                 .build();

//                 Option option = Option.builder()
//                                 .textEnglish("Original Option")
//                                 .isCorrect(true)
//                                 .question(question)
//                                 .build();

//                 List<Option> options = new ArrayList<>();
//                 options.add(option);

//                 question.setOptions(options);

//                 List<Question> questions = new ArrayList<>();
//                 questions.add(question);
//                 module.setQuestions(questions);

//                 module = moduleRepository.save(module);

//                 Question existingQuestion = module.getQuestions().get(0);
//                 Option existingOption = existingQuestion.getOptions().get(0);

//                 OptionDTO updatedOption = OptionDTO.builder()
//                                 .id(existingOption.getId())
//                                 .textEnglish("Updated Option Text")
//                                 .isCorrect(false)
//                                 .build();

//                 QuestionDTO updatedQuestion = QuestionDTO.builder()
//                                 .id(existingQuestion.getId())
//                                 .textEnglish(existingQuestion.getTextEnglish())
//                                 .options(List.of(updatedOption))
//                                 .build();

//                 ModuleDTO updateDTO = ModuleDTO.builder()
//                                 .id(module.getId())
//                                 .nameEnglish(module.getNameEnglish())
//                                 .descriptionEnglish(module.getDescriptionEnglish())
//                                 .questions(List.of(updatedQuestion))
//                                 .build();

//                 ModuleDTO updatedModule = moduleService.updateModule(updateDTO, null);
//                 OptionDTO updated = updatedModule.getQuestions().get(0).getOptions().get(0);

//                 assertThat(updated.getTextEnglish()).isEqualTo("Updated Option Text");
//                 assertThat(updated.getIsCorrect()).isFalse();
//         }

//         @Test
//         void givenMissingQuestionInUpdate_whenUpdateModule_thenQuestionIsDeleted() throws Exception {
//                 Module existingModule = moduleRepository.findAll().get(0);
//                 int originalSize = existingModule.getQuestions().size();

//                 ModuleDTO updateDTO = ModuleDTO.builder()
//                                 .id(existingModule.getId())
//                                 .nameEnglish(existingModule.getNameEnglish())
//                                 .descriptionEnglish(existingModule.getDescriptionEnglish())
//                                 .questions(List.of())
//                                 .build();

//                 ModuleDTO updatedModule = moduleService.updateModule(updateDTO, null);
//                 assertThat(updatedModule.getQuestions()).isEmpty();

//                 Module savedModule = moduleRepository.findById(existingModule.getId()).orElseThrow();
//                 assertThat(savedModule.getQuestions()).isEmpty();
//         }

//         @Test
//         void givenQuestionImages_whenProcessModule_thenImagesAreSetCorrectly() throws Exception {

//                 byte[] enBytes = "EnglishImage".getBytes();
//                 byte[] deBytes = "GermanImage".getBytes();
//                 byte[] frBytes = "FrenchImage".getBytes();
//                 byte[] nlBytes = "DutchImage".getBytes();

//                 MultipartFile enFile = new MockMultipartFile("en", "en.png", "image/png", enBytes);
//                 MultipartFile deFile = new MockMultipartFile("de", "de.png", "image/png", deBytes);
//                 MultipartFile frFile = new MockMultipartFile("fr", "fr.png", "image/png", frBytes);
//                 MultipartFile nlFile = new MockMultipartFile("nl", "nl.png", "image/png", nlBytes);

//                 Map<String, MultipartFile> questionImages = new HashMap<>();
//                 String baseKey = "questionImages[0][0]";
//                 questionImages.put(baseKey + "[en]", enFile);
//                 questionImages.put(baseKey + "[de]", deFile);
//                 questionImages.put(baseKey + "[fr]", frFile);
//                 questionImages.put(baseKey + "[nl]", nlFile);

//                 QuestionDTO questionDTO = QuestionDTO.builder()
//                                 .textEnglish("What is 5+5?")
//                                 .options(List.of(OptionDTO.builder().textEnglish("10").isCorrect(true).build()))
//                                 .build();

//                 ModuleDTO moduleDTO = ModuleDTO.builder()
//                                 .nameEnglish("Image Module")
//                                 .descriptionEnglish("Image Test")
//                                 .trainingID(training1.getId())
//                                 .questions(List.of(questionDTO))
//                                 .build();

//                 QuestionDTO updatedQuestionDTO = processQuestionImages(questionImages, moduleDTO.getQuestions().get(0));

//                 assertTrue(Arrays.equals(toPrimitiveBytes(updatedQuestionDTO.getPictureEnglish()), enBytes));
//                 assertTrue(Arrays.equals(toPrimitiveBytes(updatedQuestionDTO.getPictureGerman()), deBytes));
//                 assertTrue(Arrays.equals(toPrimitiveBytes(updatedQuestionDTO.getPictureFrench()), frBytes));
//                 assertTrue(Arrays.equals(toPrimitiveBytes(updatedQuestionDTO.getPictureDutch()), nlBytes));
//         }

//         // endregion
//         // region --- Getter Tests ---

//         @Test
//         void givenExistingTrainingId_whenGetModulesForTraining_thenReturnModules() {
//                 Long trainingId = training1.getId();

//                 List<ModuleDTO> modules = moduleService.getModulesForTraining(trainingId);

//                 assertThat(modules).isNotNull()
//                                 .hasSize(2)
//                                 .extracting(ModuleDTO::getNameEnglish)
//                                 .containsExactlyInAnyOrder("Module 1", "Module 2");
//         }

//         @Test
//         void givenNonExistingTrainingId_whenGetModulesForTraining_thenThrowModuleNotFoundException() {
//                 Long nonExistingTrainingId = -1L;

//                 assertThatThrownBy(() -> moduleService.getModulesForTraining(nonExistingTrainingId))
//                                 .isInstanceOf(ModuleNotFoundException.class)
//                                 .hasMessage("No modules found for training ID: " + nonExistingTrainingId);
//         }

//         @Test
//         void givenTrainingIdWithOneModule_whenGetModulesForTraining_thenReturnSingleModule() {
//                 Long trainingId = training2.getId();

//                 List<ModuleDTO> modules = moduleService.getModulesForTraining(trainingId);

//                 assertThat(modules).isNotNull()
//                                 .hasSize(1)
//                                 .extracting(ModuleDTO::getNameEnglish)
//                                 .containsExactly("Module 3");
//         }

//         @Test
//         void givenTrainingWithNoModules_whenGetModulesForTraining_thenThrowModuleNotFoundException() {
//                 Training trainingWithNoModules = createTraining("No Modules Training", "Description");
//                 Training savedTrainingWithNoModules = trainingRepository.save(trainingWithNoModules);

//                 assertThatThrownBy(() -> moduleService.getModulesForTraining(savedTrainingWithNoModules.getId()))
//                                 .isInstanceOf(ModuleNotFoundException.class)
//                                 .hasMessage("No modules found for training ID: " + savedTrainingWithNoModules.getId());
//         }

//         @Test
//         void givenValidModuleId_whenGetModuleDTO_thenReturnModuleDTO() {
//                 Module existingModule = moduleRepository.findAll().get(1);

//                 ModuleDTO result = moduleService.getModuleDTO(existingModule.getId());

//                 assertThat(result)
//                                 .isNotNull()
//                                 .extracting(ModuleDTO::getId, ModuleDTO::getNameEnglish,
//                                                 ModuleDTO::getDescriptionEnglish)
//                                 .containsExactly(existingModule.getId(), existingModule.getNameEnglish(),
//                                                 existingModule.getDescriptionEnglish());
//         }

//         @Test
//         void givenInvalidModuleId_whenGetModuleDTO_thenThrowModuleNotFoundException() {
//                 Long invalidModuleId = 999L;

//                 assertThatThrownBy(() -> moduleService.getModuleDTO(invalidModuleId))
//                                 .isInstanceOf(ModuleNotFoundException.class)
//                                 .hasMessage("Module not found with ID: " + invalidModuleId);
//         }

//         @Test
//         void givenTrainingWithActiveModules_whenGetActiveModulesForTraining_thenReturnCorrectModules() {
//                 Training training = trainingRepository.save(new Training());
//                 moduleRepository.save(Module.builder()
//                                 .training(training)
//                                 .nameEnglish("Active Module")
//                                 .descriptionEnglish("Active Module Description")
//                                 .active(true)
//                                 .build());

//                 List<ActiveModuleDTO> activeModules = moduleService.getActiveModulesForTraining(training.getId(), "en",
//                                 "testClient");

//                 assertThat(activeModules)
//                                 .hasSize(1)
//                                 .extracting(ActiveModuleDTO::getName, ActiveModuleDTO::getDescription);

//                 assertThat(activeModules.get(0).getName()).isEqualTo("Active Module");
//                 assertThat(activeModules.get(0).getDescription()).isEqualTo("Active Module Description");

//         }

//         @Test
//         void givenTrainingWithNoActiveModules_whenGetActiveModulesForTraining_thenThrowException() {
//                 Training training = trainingRepository.save(new Training());

//                 assertThatThrownBy(
//                                 () -> moduleService.getActiveModulesForTraining(training.getId(), "en", "testClient"))
//                                 .isInstanceOf(IllegalArgumentException.class)
//                                 .hasMessage("No modules found for training ID: " + training.getId());
//         }
//         // endregion
//         // region --- Helper Methods ---

//         private Training createTraining(String nameEnglish, String descriptionEnglish) {
//                 return Training.builder()
//                                 .nameEnglish(nameEnglish)
//                                 .descriptionEnglish(descriptionEnglish)
//                                 .build();
//         }

//         private Module createModule(String nameEnglish, String descriptionEnglish, Training training) {
//                 return Module.builder()
//                                 .nameEnglish(nameEnglish)
//                                 .descriptionEnglish(descriptionEnglish)
//                                 .training(training)
//                                 .build();
//         }

//         private ModuleDTO createModuleWithInvalidLanguageData(String language, boolean setName) {
//                 ModuleDTO.ModuleDTOBuilder builder = ModuleDTO.builder()
//                                 .active(false)
//                                 .nameEnglish("New Module")
//                                 .descriptionEnglish("New Module Description")
//                                 .trainingID(training1.getId());

//                 switch (language) {
//                         case "Dutch":
//                                 if (setName) {
//                                         builder.nameDutch("Nieuwe Module").descriptionDutch(null);
//                                 } else {
//                                         builder.nameDutch(null).descriptionDutch("Beschrijving");
//                                 }
//                                 break;
//                         case "German":
//                                 if (setName) {
//                                         builder.nameGerman("Neuer Modul").descriptionGerman(null);
//                                 } else {
//                                         builder.nameGerman(null).descriptionGerman("Beschreibung");
//                                 }
//                                 break;
//                         case "French":
//                                 if (setName) {
//                                         builder.nameFrench("Nouveau Module").descriptionFrench(null);
//                                 } else {
//                                         builder.nameFrench(null).descriptionFrench("Description");
//                                 }
//                                 break;
//                         default:
//                                 throw new UnsupportedOperationException("Unsupported language: " + language);
//                 }
//                 return builder.build();
//         }

//         private ModuleDTO createModuleWithInvalidLanguageDataForUpdate(Long moduleId, String language,
//                         boolean setName) {
//                 ModuleDTO.ModuleDTOBuilder builder = ModuleDTO.builder()
//                                 .id(moduleId)
//                                 .active(false)
//                                 .nameEnglish("New Module")
//                                 .descriptionEnglish("New Module Description")
//                                 .trainingID(training1.getId());

//                 switch (language) {
//                         case "Dutch":
//                                 if (setName) {
//                                         builder.nameDutch("Nieuwe Module").descriptionDutch(null);
//                                 } else {
//                                         builder.nameDutch(null).descriptionDutch("Beschrijving");
//                                 }
//                                 break;
//                         case "German":
//                                 if (setName) {
//                                         builder.nameGerman("Neuer Modul").descriptionGerman(null);
//                                 } else {
//                                         builder.nameGerman(null).descriptionGerman("Beschreibung");
//                                 }
//                                 break;
//                         case "French":
//                                 if (setName) {
//                                         builder.nameFrench("Nouveau Module").descriptionFrench(null);
//                                 } else {
//                                         builder.nameFrench(null).descriptionFrench("Description");
//                                 }
//                                 break;
//                         default:
//                                 throw new UnsupportedOperationException("Unsupported language: " + language);
//                 }
//                 return builder.build();
//         }

//         @ParameterizedTest
//         @ValueSource(strings = { "en", "nl", "de", "fr" })
//         void givenTrainingWithActiveModulesInDifferentLanguages_whenGetActiveModulesForTraining_thenReturnCorrectLanguage(
//                         String lang) {
//                 Training training = trainingRepository.save(new Training());
//                 Module activeModule = moduleRepository.save(Module.builder()
//                                 .training(training)
//                                 .nameEnglish("English Module")
//                                 .descriptionEnglish("English Description")
//                                 .nameDutch("Dutch Module")
//                                 .descriptionDutch("Dutch Description")
//                                 .nameGerman("German Module")
//                                 .descriptionGerman("German Description")
//                                 .nameFrench("French Module")
//                                 .descriptionFrench("French Description")
//                                 .active(true)
//                                 .build());

//                 List<ActiveModuleDTO> activeModules = moduleService.getActiveModulesForTraining(training.getId(), lang,
//                                 "testClient");

//                 String expectedName = switch (lang) {
//                         case "nl" -> activeModule.getNameDutch();
//                         case "de" -> activeModule.getNameGerman();
//                         case "fr" -> activeModule.getNameFrench();
//                         case "en" -> activeModule.getNameEnglish();
//                         default -> throw new IllegalStateException("Unexpected language: " + lang);
//                 };

//                 assertThat(activeModules)
//                                 .hasSize(1)
//                                 .extracting(ActiveModuleDTO::getName)
//                                 .containsExactly(expectedName);
//         }

//         private QuestionDTO processQuestionImages(Map<String, MultipartFile> questionImages, QuestionDTO questionDTO)
//                         throws IOException {
//                 int qIndex = 0; // assuming we're working with the first question in the list

//                 // Prepare a builder to modify the question
//                 QuestionDTO.QuestionDTOBuilder qb = questionDTO.builder();

//                 if (questionImages != null) {
//                         String baseKey = String.format("questionImages[%d][%d]", 0, qIndex);

//                         // Process English Image
//                         MultipartFile en = questionImages.get(baseKey + "[en]");
//                         if (en != null && !en.isEmpty()) {
//                                 qb.pictureEnglish(toBytes(en));
//                         }

//                         // Process German Image
//                         MultipartFile de = questionImages.get(baseKey + "[de]");
//                         if (de != null && !de.isEmpty()) {
//                                 qb.pictureGerman(toBytes(de));
//                         }

//                         // Process French Image
//                         MultipartFile fr = questionImages.get(baseKey + "[fr]");
//                         if (fr != null && !fr.isEmpty()) {
//                                 qb.pictureFrench(toBytes(fr));
//                         }

//                         // Process Dutch Image
//                         MultipartFile nl = questionImages.get(baseKey + "[nl]");
//                         if (nl != null && !nl.isEmpty()) {
//                                 qb.pictureDutch(toBytes(nl));
//                         }
//                 }

//                 return qb.build(); // Return the updated question
//         }

//         private Byte[] toBytes(MultipartFile file) throws IOException {
//                 byte[] raw = file.getBytes();
//                 Byte[] boxed = new Byte[raw.length];
//                 for (int i = 0; i < raw.length; i++) {
//                         boxed[i] = raw[i];
//                 }
//                 return boxed;
//         }

//         private byte[] toPrimitiveBytes(Byte[] byteObjectArray) {
//                 byte[] byteArray = new byte[byteObjectArray.length];
//                 for (int i = 0; i < byteObjectArray.length; i++) {
//                         byteArray[i] = byteObjectArray[i];
//                 }
//                 return byteArray;
//         }

//         // endregion
// }
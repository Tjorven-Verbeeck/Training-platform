package ap.periskal.backend.service;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
import ap.periskal.backend.exception.validation.module.InvalidModuleDataException;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.testdata.ModuleDTOBuilder;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional
public class ModuleServiceTest {

    private final ModuleRepository moduleRepository;
    private final TrainingRepository trainingRepository;
    private final ModuleService moduleService;

    private Training training1;
    private Training training2;

    private static final String TRAINING_NAME_1 = "Training 1";
    private static final String TRAINING_DESC_1 = "Description for Training 1";
    private static final String TRAINING_NAME_2 = "Training 2";
    private static final String TRAINING_DESC_2 = "Description for Training 2";

    public ModuleServiceTest(ModuleRepository moduleRepository, TrainingRepository trainingRepository,
                             ModuleService moduleService) {
        this.moduleRepository = moduleRepository;
        this.trainingRepository = trainingRepository;
        this.moduleService = moduleService;
    }

    @BeforeEach
    void setUp() {
        moduleRepository.deleteAll();
        trainingRepository.deleteAll();

        training1 = createTraining(TRAINING_NAME_1, TRAINING_DESC_1);
        training2 = createTraining(TRAINING_NAME_2, TRAINING_DESC_2);

        training1 = trainingRepository.save(training1);
        training2 = trainingRepository.save(training2);

        moduleRepository.saveAll(List.of(
            createModule("Module 1", "Description of Module 1", training1),
            createModule("Module 2", "Description of Module 2", training1),
            createModule("Module 3", "Description of Module 3", training2)
        ));
    }

    @Test
    void givenExistingTrainingId_whenGetModulesForTraining_thenReturnModules() {
        Long trainingId = training1.getId();

        List<ModuleDTO> modules = moduleService.getModulesForTraining(trainingId);

        assertThat(modules).isNotNull()
                           .hasSize(2)
                           .extracting(ModuleDTO::getNameEnglish)
                           .containsExactlyInAnyOrder("Module 1", "Module 2");
    }

    @Test
    void givenNonExistingTrainingId_whenGetModulesForTraining_thenThrowModuleNotFoundException() {
        Long nonExistingTrainingId = -1L;

        assertThatThrownBy(() -> moduleService.getModulesForTraining(nonExistingTrainingId))
            .isInstanceOf(ModuleNotFoundException.class)
            .hasMessage("No modules found for training ID: " + nonExistingTrainingId);
    }

    @Test
    void givenTrainingIdWithOneModule_whenGetModulesForTraining_thenReturnSingleModule() {
        Long trainingId = training2.getId();

        List<ModuleDTO> modules = moduleService.getModulesForTraining(trainingId);

        assertThat(modules).isNotNull()
                           .hasSize(1)
                           .extracting(ModuleDTO::getNameEnglish)
                           .containsExactly("Module 3");
    }

    @Test
    void givenValidModuleData_whenCreateModule_thenReturnCreatedModule() {
        ModuleDTO moduleDTO = new ModuleDTOBuilder()
            .withActive(false)
            .withNameEnglish("New Module")
            .withDescriptionEnglish("New Module Description")
            .withTrainingID(training1.getId())
            .build();

        ModuleDTO createdModule = moduleService.createModule(moduleDTO);

        assertThat(createdModule.getId()).isNotNull();
        assertThat(createdModule)
            .extracting(ModuleDTO::getNameEnglish, ModuleDTO::getDescriptionEnglish, ModuleDTO::isActive)
            .containsExactly("New Module", "New Module Description", false);
    }

    @Test
    void givenInvalidEnglishName_whenCreateModule_thenThrowInvalidModuleDataException() {
        ModuleDTO moduleDTO = new ModuleDTOBuilder()
            .withNameEnglish("")
            .withDescriptionEnglish("New Module Description")
            .withTrainingID(training1.getId())
            .build();

        assertThatThrownBy(() -> moduleService.createModule(moduleDTO))
            .isInstanceOf(InvalidModuleDataException.class)
            .hasMessage("English module name cannot be empty");
    }

    @Test
    void givenInvalidEnglishDescription_whenCreateModule_thenThrowInvalidModuleDataException() {
        ModuleDTO moduleDTO = new ModuleDTOBuilder()
            .withNameEnglish("New Module")
            .withDescriptionEnglish("")
            .withTrainingID(training1.getId())
            .build();

        assertThatThrownBy(() -> moduleService.createModule(moduleDTO))
            .isInstanceOf(InvalidModuleDataException.class)
            .hasMessage("English module description cannot be empty");
    }

    @ParameterizedTest
    @ValueSource(strings = {"Dutch", "German", "French"})
    void givenInvalidLanguageData_whenCreateModule_thenThrowInvalidModuleDataException(String language) {
        ModuleDTO moduleDTO = createModuleWithInvalidLanguageData(language);
        String expectedMessage = "Both name and description must be filled or both empty for " + language;

        assertThatThrownBy(() -> moduleService.createModule(moduleDTO))
            .isInstanceOf(InvalidModuleDataException.class)
            .hasMessage(expectedMessage);
    }

    @Test
    void givenValidModuleId_whenGetModuleDTO_thenReturnModuleDTO() {
        Module existingModule = moduleRepository.findAll().get(1);

        ModuleDTO result = moduleService.getModuleDTO(existingModule.getId());

        assertThat(result)
            .isNotNull()
            .extracting(ModuleDTO::getId, ModuleDTO::getNameEnglish, ModuleDTO::getDescriptionEnglish)
            .containsExactly(existingModule.getId(), existingModule.getNameEnglish(), existingModule.getDescriptionEnglish());
    }

    @Test
    void givenInvalidModuleId_whenGetModuleDTO_thenThrowModuleNotFoundException() {
        Long invalidModuleId = 999L;

        assertThatThrownBy(() -> moduleService.getModuleDTO(invalidModuleId))
            .isInstanceOf(ModuleNotFoundException.class)
            .hasMessage("Module not found with ID: " + invalidModuleId);
    }

    @Test
    void givenInvalidEnglishName_whenUpdateModule_thenThrowInvalidModuleDataException() {
        ModuleDTO moduleDTO = new ModuleDTOBuilder()
            .withNameEnglish("")
            .withDescriptionEnglish("New Module Description")
            .withTrainingID(training1.getId())
            .build();

        assertThatThrownBy(() -> moduleService.updateModule(moduleDTO))
            .isInstanceOf(InvalidModuleDataException.class)
            .hasMessage("English module name cannot be empty");
    }

    @Test
    void givenInvalidEnglishDescription_whenUpdateModule_thenThrowInvalidModuleDataException() {
        ModuleDTO moduleDTO = new ModuleDTOBuilder()
            .withNameEnglish("New Module")
            .withDescriptionEnglish("")
            .withTrainingID(training1.getId())
            .build();

        assertThatThrownBy(() -> moduleService.updateModule(moduleDTO))
            .isInstanceOf(InvalidModuleDataException.class)
            .hasMessage("English module description cannot be empty");
    }

    @ParameterizedTest
    @ValueSource(strings = {"Dutch", "German", "French"})
    void givenInvalidLanguageData_whenUpdateModule_thenThrowInvalidModuleDataException(String language) {
        ModuleDTO moduleDTO = createModuleWithInvalidLanguageData(language);
        String expectedMessage = "Both name and description must be filled or both empty for " + language;

        assertThatThrownBy(() -> moduleService.updateModule(moduleDTO))
            .isInstanceOf(InvalidModuleDataException.class)
            .hasMessage(expectedMessage);
    }


    private Training createTraining(String nameEnglish, String descriptionEnglish) {
        Training training = new Training();
        training.setNameEnglish(nameEnglish);
        training.setDescriptionEnglish(descriptionEnglish);
        return training;
    }

    private Module createModule(String nameEnglish, String descriptionEnglish, Training training) {
        return new Module(null, false, nameEnglish, descriptionEnglish, null, null, null, null, null, null, training, new ArrayList<>());
    }

    private ModuleDTO createModuleWithInvalidLanguageData(String language) {
        ModuleDTOBuilder builder = new ModuleDTOBuilder()
            .withActive(false)
            .withNameEnglish("New Module")
            .withDescriptionEnglish("New Module Description")
            .withTrainingID(training1.getId());

        switch (language) {
            case "Dutch":
                builder.withNameDutch("Nieuwe Module naam");
                break;
            case "German":
                builder.withNameGerman("Neuer Modulname");
                break;
            case "French":
                builder.withNameFrench("Nom du module français");
                break;
            default:
                throw new UnsupportedOperationException("Unsupported language: " + language);
        }

        return builder.build();
    }
}
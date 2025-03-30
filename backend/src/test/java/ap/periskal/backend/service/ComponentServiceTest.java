package ap.periskal.backend.service;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional
public class ComponentServiceTest {

    private final ComponentService componentService;
    private final ComponentRepository componentRepository;
    private final ModuleRepository moduleRepository;
    private final TrainingRepository trainingRepository;

    private Training training;
    private Module module;

    public ComponentServiceTest(ComponentService componentService, ComponentRepository componentRepository,
                                ModuleRepository moduleRepository, TrainingRepository trainingRepository) {
        this.componentService = componentService;
        this.componentRepository = componentRepository;
        this.moduleRepository = moduleRepository;
        this.trainingRepository = trainingRepository;
    }

    @BeforeEach
    void setUp() {
        componentRepository.deleteAll();
        moduleRepository.deleteAll();
        trainingRepository.deleteAll();

        training = createTraining("Test Training", "Description of Test Training");
        training = trainingRepository.save(training);

        module = createModule("Test Module", "Description of Test Module", training);
        module = moduleRepository.save(module);

        componentRepository.saveAll(List.of(
                createComponent("Component 1 EN", "Component 1 NL", "Component 1 DE", "Component 1 FR", true, module),
                createComponent("Component 2 EN", "Component 2 NL", "Component 2 DE", "Component 2 FR", false, module)
        ));
    }

    @Test
    void givenValidComponentData_whenCreateComponent_thenReturnCreatedComponent() {
        ComponentDTO componentDTO = ComponentDTO.builder()
                .textEnglish("New Component")
                .active(true)
                .moduleId(module.getId())
                .build();

        ComponentDTO response = componentService.createComponent(componentDTO);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isNotNull();
        assertThat(response.getTextEnglish()).isEqualTo("New Component");
        assertThat(response.isActive()).isTrue();
        assertThat(response.getModuleId()).isEqualTo(module.getId());
    }

    @Test
    void givenInvalidModuleId_whenCreateComponent_thenThrowModuleNotFoundException() {
        ComponentDTO componentDTO = ComponentDTO.builder()
                .textEnglish("New Component")
                .active(true)
                .moduleId(999L)
                .build();

        assertThatThrownBy(() -> componentService.createComponent(componentDTO))
                .isInstanceOf(ModuleNotFoundException.class)
                .hasMessage("Module not found with ID: 999");
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "nl", "de", "fr"})
    void givenModuleIdAndLanguageCode_whenGetComponentsByModule_thenReturnComponentsInCorrectLanguage(String langCode) {
        String expectedText1 = switch (langCode) {
            case "en" -> "Component 1 EN";
            case "nl" -> "Component 1 NL";
            case "de" -> "Component 1 DE";
            case "fr" -> "Component 1 FR";
            default -> throw new IllegalArgumentException("Unsupported language code: " + langCode);
        };
        String expectedText2 = switch (langCode) {
            case "en" -> "Component 2 EN";
            case "nl" -> "Component 2 NL";
            case "de" -> "Component 2 DE";
            case "fr" -> "Component 2 FR";
            default -> throw new IllegalArgumentException("Unsupported language code: " + langCode);
        };

        List<ComponentShowDTO> components = componentService.getComponentsByModule(module.getId(), langCode);

        assertThat(components).hasSize(2);
        assertThat(components).extracting(ComponentShowDTO::getText)
                .containsExactlyInAnyOrder(expectedText1, expectedText2);
    }

    @Test
    void givenInvalidComponentId_whenUpdateComponent_thenThrowComponentNotFoundException() {
        ComponentDTO componentDTO = ComponentDTO.builder()
                .id(999L)
                .textEnglish("Updated Text")
                .active(true)
                .moduleId(module.getId())
                .build();

        assertThatThrownBy(() -> componentService.updateComponent(componentDTO))
                .isInstanceOf(ComponentNotFoundException.class)
                .hasMessage("Component not found with ID: 999");
    }

    @Test
    void givenExistingComponentIdAndLanguageCode_whenGetComponent_thenReturnComponent() {
        Component existingComponent = componentRepository.findAll().get(0);
        String langCode = "en";
        String expectedText = "Component 1 EN";

        ComponentShowDTO response = componentService.getComponent(existingComponent.getId(), langCode);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(existingComponent.getId());
        assertThat(response.getText()).isEqualTo(expectedText);
        assertThat(response.getModuleId()).isEqualTo(module.getId());
    }

    @Test
    void givenNonExistingComponentIdAndLanguageCode_whenGetComponent_thenThrowComponentNotFoundException() {
        Long nonExistingId = 999L;
        String langCode = "en";

        assertThatThrownBy(() -> componentService.getComponent(nonExistingId, langCode))
                .isInstanceOf(ComponentNotFoundException.class)
                .hasMessage("Component not found with ID: 999");
    }

    

    private Training createTraining(String nameEnglish, String descriptionEnglish) {
        return Training.builder()
                .active(false)
                .nameEnglish(nameEnglish)
                .descriptionEnglish(descriptionEnglish)
                .build();
    }

    private Module createModule(String nameEnglish, String descriptionEnglish, Training training) {
        return Module.builder()
                .active(true)
                .nameEnglish(nameEnglish)
                .descriptionEnglish(descriptionEnglish)
                .training(training)
                .build();
    }

    private Component createComponent(String textEnglish, String textDutch, String textGerman, String textFrench,
                                      boolean active, Module module) {
        return Component.builder()
                .textEnglish(textEnglish)
                .textDutch(textDutch)
                .textGerman(textGerman)
                .textFrench(textFrench)
                .active(active)
                .module(module)
                .build();
    }
}
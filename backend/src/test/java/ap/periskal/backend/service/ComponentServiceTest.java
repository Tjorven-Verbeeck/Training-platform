package ap.periskal.backend.service;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowAdminDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
import ap.periskal.backend.exception.validation.UnsupportedLanguageException;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;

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
class ComponentServiceTest {

        private final ComponentService componentService;
        private final ComponentRepository componentRepository;
        private final ModuleRepository moduleRepository;
        private final TrainingRepository trainingRepository;
        private final UserRepository userRepository;

        private Training training;
        private Module module;

        ComponentServiceTest(ComponentService componentService, ComponentRepository componentRepository,
                        ModuleRepository moduleRepository, TrainingRepository trainingRepository,
                        UserRepository userRepository) {
                this.componentService = componentService;
                this.componentRepository = componentRepository;
                this.moduleRepository = moduleRepository;
                this.trainingRepository = trainingRepository;
                this.userRepository = userRepository;
        }

        @BeforeEach
        void setUp() {
                componentRepository.deleteAll();
                moduleRepository.deleteAll();
                trainingRepository.deleteAll();
                userRepository.deleteAll();

                training = createTraining("Test Training", "Description of Test Training");
                training = trainingRepository.save(training);

                module = createModule("Test Module", "Description of Test Module", training);
                module = moduleRepository.save(module);

                User user = new User();
                user.setUserId("testClient");
                userRepository.save(user);

                componentRepository.saveAll(List.of(
                                createComponent("Component 1 EN", "Component 1 NL", "Component 1 DE", "Component 1 FR",
                                                true, module),
                                createComponent("Component 2 EN", "Component 2 NL", "Component 2 DE", "Component 2 FR",
                                                false, module)));
        }

        @Test
        void givenValidComponentData_whenCreateComponent_thenReturnCreatedComponent() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New Component")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                ComponentDTO response = componentService.createComponent(componentDTO, null, null);

                assertThat(response).isNotNull();
                assertThat(response.getId()).isNotNull();
                assertThat(response.getTextEnglish()).isEqualTo("New Component");
                assertThat(response.isActive()).isTrue();
                assertThat(response.getModuleId()).isEqualTo(module.getId());
                assertThat(response.getVideoPathEnglish()).isNull(); // No media uploaded
        }

        @Test
        void givenComponentDataWithAllFields_whenCreateComponent_thenReturnCreatedComponent() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New EN")
                                .textDutch("New NL")
                                .textGerman("New DE")
                                .textFrench("New FR")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                ComponentDTO response = componentService.createComponent(componentDTO, null, null);

                assertThat(response).isNotNull();
                assertThat(response.getTextEnglish()).isEqualTo("New EN");
                assertThat(response.getTextDutch()).isEqualTo("New NL");
                assertThat(response.getTextGerman()).isEqualTo("New DE");
                assertThat(response.getTextFrench()).isEqualTo("New FR");
                assertThat(response.isActive()).isTrue();
                assertThat(response.getModuleId()).isEqualTo(module.getId());
                assertThat(response.getVideoPathDutch()).isNull(); // No media uploaded
        }

        @Test
        void givenInvalidModuleId_whenCreateComponent_thenThrowModuleNotFoundException() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New Component")
                                .active(true)
                                .moduleId(999L)
                                .build();

                assertThatThrownBy(() -> componentService.createComponent(componentDTO, null, null))
                                .isInstanceOf(ModuleNotFoundException.class)
                                .hasMessageContaining("Module not found with ID: 999");
        }

        @Test
        void givenExistingComponentIdAndUpdatedData_whenUpdateComponent_thenReturnUpdatedComponent() throws Exception {
                Component existingComponent = componentRepository.findAll().stream().findFirst()
                                .orElseThrow(() -> new IllegalStateException("No component found"));
                ComponentDTO updateDTO = ComponentDTO.builder()
                                .id(existingComponent.getId())
                                .textEnglish("Updated Text")
                                .active(false)
                                .moduleId(module.getId())
                                .build();

                ComponentDTO response = componentService.updateComponent(updateDTO, null, null);

                assertThat(response)
                                .isNotNull()
                                .extracting(ComponentDTO::getId, ComponentDTO::getTextEnglish,
                                                ComponentDTO::isActive, ComponentDTO::getModuleId)
                                .containsExactly(existingComponent.getId(), "Updated Text", false,
                                                module.getId());

                Component updatedComponent = componentRepository.findById(existingComponent.getId())
                                .orElseThrow(() -> new IllegalStateException("Component not found afterupdate"));
                assertThat(updatedComponent.getTextEnglish()).isEqualTo("Updated Text");
                assertThat(updatedComponent.getActive()).isFalse();
        }

        @Test
        void givenInvalidComponentId_whenUpdateComponent_thenThrowComponentNotFoundException() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .id(999L)
                                .textEnglish("Updated Text")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                assertThatThrownBy(() -> componentService.updateComponent(componentDTO, null, null))
                                .isInstanceOf(ComponentNotFoundException.class)
                                .hasMessageContaining("Component not found with ID: 999");
        }

        @ParameterizedTest
        @ValueSource(strings = { "en", "nl", "de", "fr" })
        void givenModuleIdAndLanguageCode_whenGetComponentsByModule_thenReturnComponentsInCorrectLanguage(
                        String langCode) {
                String expectedText1 = switch (langCode) {
                        case "en" -> "Component 1 EN";
                        case "nl" -> "Component 1 NL";
                        case "de" -> "Component 1 DE";
                        case "fr" -> "Component 1 FR";
                        default -> throw new IllegalArgumentException("Unsupported language code: " + langCode);
                };

                List<ComponentShowDTO> components = componentService.getActiveComponentsByModule(module.getId(),
                                "testClient", langCode);

                assertThat(components).hasSize(1);
                assertThat(components).extracting(ComponentShowDTO::getText)
                                .containsExactlyInAnyOrder(expectedText1);
        }

        @Test
        void givenUnsupportedLanguage_whenGetComponentsByModule_thenThrowUnsupportedLanguageException() {
                assertThatThrownBy(
                                () -> componentService.getActiveComponentsByModule(module.getId(), "testClient", "es"))
                                .isInstanceOf(UnsupportedLanguageException.class)
                                .hasMessageContaining("Unsupported language: es");
        }

        @Test
        void givenModuleIdWithNoComponents_whenGetComponentsByModule_thenThrowComponentNotFoundException() {
                Module newModule = createModule("Empty Module", "No components", training);
                Module savedModule = moduleRepository.save(newModule);

                assertThatThrownBy(() -> componentService.getActiveComponentsByModule(savedModule.getId(), "testClient",
                                "en"))
                                .isInstanceOf(ComponentNotFoundException.class)
                                .hasMessageContaining("No components found for module ID: " + savedModule.getId());
        }

        @Test
        void givenExistingComponentId_whenGetComponent_thenReturnComponent() {
                Component existingComponent = componentRepository.findAll().get(0);
                String expectedText = "Component 1 EN";

                ComponentShowAdminDTO response = componentService.getComponent(existingComponent.getId());

                assertThat(response).isNotNull();
                assertThat(response.getId()).isEqualTo(existingComponent.getId());
                assertThat(response.getTextEnglish()).isEqualTo(expectedText);
                assertThat(response.getModuleId()).isEqualTo(module.getId());
        }

        @Test
        void givenNonExistingComponentId_whenGetComponent_thenThrowComponentNotFoundException() {
                Long nonExistingId = 999L;

                assertThatThrownBy(() -> componentService.getComponent(nonExistingId))
                                .isInstanceOf(ComponentNotFoundException.class)
                                .hasMessageContaining("Component not found with ID: 999");
        }

        @Test
        void givenModuleWithInactiveComponents_whenGetActiveComponentsByModule_thenFilterOutInactiveComponents() {
                List<ComponentShowDTO> components = componentService.getActiveComponentsByModule(module.getId(),
                                "testClient", "en");
                assertThat(components).hasSize(1);
                assertThat(components).extracting(ComponentShowDTO::getText)
                                .containsExactlyInAnyOrder("Component 1 EN");
        }

        @Test
        void givenModuleWithComponents_whenGetComponentsByModule_thenReturnComponentShowAdminDTOList() {
                List<ComponentShowAdminDTO> response = componentService.getComponentsByModule(module.getId());

                assertThat(response).isNotEmpty();
                assertThat(response.get(0).getModuleId()).isEqualTo(module.getId());
        }

        @Test
        void givenModuleWithoutComponents_whenGetComponentsByModule_thenThrowComponentNotFoundException() {
                Module emptyModule = createModule("Empty Module", "No components", training);
                moduleRepository.save(emptyModule);

                assertThatThrownBy(() -> componentService.getComponentsByModule(emptyModule.getId()))
                                .isInstanceOf(ComponentNotFoundException.class)
                                .hasMessageContaining("No components found for module ID: " + emptyModule.getId());
        }

        @Test
        void givenActiveComponentsByModule_userNotFound_progressMapIsEmpty() {
                List<ComponentShowDTO> result = componentService.getActiveComponentsByModule(
                                module.getId(), "unknownUser", "en");

                assertThat(result).isNotEmpty();
                assertThat(result).allSatisfy(dto -> {
                        assertThat(dto.getActive()).isTrue();
                        assertThat(dto.getProgress()).isFalse();
                });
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
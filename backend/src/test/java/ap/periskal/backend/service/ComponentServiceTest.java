package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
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

                training = Training.builder()
                                .id(null)
                                .active(false)
                                .nameEnglish("Test Training")
                                .descriptionEnglish("Description of Test Training")
                                .build();

                training = trainingRepository.save(training);

                module = Module.builder()
                                .id(null)
                                .active(true)
                                .nameEnglish("Test Module")
                                .descriptionEnglish("Description of Test Module")
                                .training(training)
                                .build();

                module = moduleRepository.save(module);

                Component component1 = Component.builder()
                                .id(null)
                                .textEnglish("Component 1")
                                .textGerman("Component 1")
                                .textFrench("Component 1")
                                .textDutch("Component 1")
                                .active(true)
                                .module(module)
                                .build();

                Component component2 = Component.builder()
                                .id(null)
                                .textEnglish("Component 2")
                                .textDutch("Component 2")
                                .textFrench("Component 2")
                                .textGerman("Component 2")
                                .active(false)
                                .module(module)
                                .build();

                componentRepository.saveAll(List.of(component1, component2));
        }

        @Test
        void givenValidTextComponent_whenCreateComponent_thenReturnComponent() throws Exception {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New Component")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                Component response = componentService.createComponent(componentDTO);

                assertNotNull(response);
                assertEquals(componentDTO.getTextEnglish(), response.getTextEnglish());
                assertEquals(componentDTO.isActive(), response.getActive());
                assertEquals(module.getId(), response.getModule().getId());
        }

        @Test
        void givenInvalidModuleId_whenCreateComponent_thenThrowException() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .textEnglish("New Component")
                                .active(true)
                                .moduleId(999L)
                                .build();

                Exception exception = assertThrows(Exception.class,
                                () -> componentService.createComponent(componentDTO));

                assertEquals("Module not found with ID: 999", exception.getMessage());
        }

        @Test
        void givenModuleIdAndEnglish_whenGetComponents_thenReturnComponents() {
                List<ComponentShowDTO> components = componentService.getComponentsByModule(module.getId(), "en");

                assertNotNull(components);
                assertEquals(2, components.size());
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 1")));
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 2")));
        }

        @Test
        void givenModuleIdAndFrench_whenGetComponents_thenReturnComponents() {
                List<ComponentShowDTO> components = componentService.getComponentsByModule(module.getId(), "fr");

                assertNotNull(components);
                assertEquals(2, components.size());
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 1")));
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 2")));
        }

        @Test
        void givenModuleIdAndGerman_whenGetComponents_thenReturnComponents() {
                List<ComponentShowDTO> components = componentService.getComponentsByModule(module.getId(), "de");

                assertNotNull(components);
                assertEquals(2, components.size());
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 1")));
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 2")));
        }

        @Test
        void givenModuleIdAndDutch_whenGetComponents_thenReturnComponents() {
                List<ComponentShowDTO> components = componentService.getComponentsByModule(module.getId(), "nl");

                assertNotNull(components);
                assertEquals(2, components.size());
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 1")));
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 2")));
        }

        @Test
        void givenInvalidComponentId_whenUpdateComponent_thenThrowException() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .id(999L)
                                .textEnglish("Updated Text")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                Exception exception = assertThrows(Exception.class,
                                () -> componentService.updateComponent(componentDTO));
                assertEquals("Component not found with ID:999", exception.getMessage());
        }

        @Test
        void givenExistingComponentId_whenGetComponent_thenReturnComponent() throws Exception {

                Component component = componentRepository.findAll().get(0);

                ComponentShowDTO response = componentService.getComponent(component.getId(), "English");

                assertNotNull(response);
                assertEquals(component.getTextEnglish(), response.getText());
        }

        @Test
        void givenNonExistingComponentId_whenGetComponent_thenThrowException() {

                Long nonExistingId = 999L;

                Exception exception = assertThrows(Exception.class,
                                () -> componentService.getComponent(nonExistingId, "English"));

                assertEquals("Component not found with ID: 999", exception.getMessage());
        }

        @Test
        void givenModuleId_whenGetComponentsByModule_thenReturnComponentsInCorrectLanguage() {
                List<ComponentShowDTO> components = componentService.getComponentsByModule(module.getId(), "English");

                assertNotNull(components);
                assertEquals(2, components.size());
                assertTrue(components.stream().anyMatch(c -> "Component 1".equals(c.getText())));
                assertTrue(components.stream().anyMatch(c -> "Component 2".equals(c.getText())));
        }

}

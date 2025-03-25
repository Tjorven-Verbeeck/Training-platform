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
                                .text("Component 1")
                                .active(true)
                                .module(module)
                                .build();

                Component component2 = Component.builder()
                                .id(null)
                                .text("Component 2")
                                .active(false)
                                .module(module)
                                .build();

                componentRepository.saveAll(List.of(component1, component2));
        }

        @Test
        void givenValidTextComponent_whenCreateComponent_thenReturnComponent() throws Exception {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .text("New Component")
                                .active(true)
                                .moduleId(module.getId())
                                .build();

                Component response = componentService.createComponent(componentDTO);

                assertNotNull(response);
                assertEquals(componentDTO.getText(), response.getText());
                assertEquals(componentDTO.isActive(), response.getActive());
                assertEquals(module.getId(), response.getModule().getId());
        }

        @Test
        void givenInvalidModuleId_whenCreateComponent_thenThrowException() {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .text("New Component")
                                .active(true)
                                .moduleId(999L) // Invalid module ID
                                .build();

                Exception exception = assertThrows(Exception.class,
                                () -> componentService.createComponent(componentDTO));

                assertEquals("Module not found with ID: 999", exception.getMessage());
        }

        @Test
        void givenModuleId_whenGetComponents_thenReturnComponents() {
                List<ComponentShowDTO> components = componentService.getComponentsByModule(module.getId());

                assertNotNull(components);
                assertEquals(2, components.size());
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 1")));
                assertTrue(components.stream().anyMatch(c -> c.getText().equals("Component 2")));
        }
}

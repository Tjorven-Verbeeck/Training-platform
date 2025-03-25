package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.service.ComponentService;
import ap.periskal.backend.service.GlobalService;

public class ComponentControllerTest {

        private ComponentController componentController;
        private ComponentService componentService;
        private GlobalService globalService;
        private MultipartFile mockImage;
        private MultipartFile mockVideo;
        private Training training;
        private Module module;

        @BeforeEach
        public void setUp() {
                componentService = Mockito.mock(ComponentService.class);
                globalService = Mockito.mock(GlobalService.class);
                componentController = new ComponentController(componentService, globalService);
                componentController.uploadDirVideo = "component/video";
                componentController.uploadDirImage = "component/image";
                mockImage = Mockito.mock(MultipartFile.class);
                mockVideo = Mockito.mock(MultipartFile.class);
                training = new Training(0L, false, "New Training", "Description of new training", "", null, null, null,
                                null, null, null, null);
                module = new Module(0L, false, "New Module", "Description of new module", null, null, null, null, null,
                                null, training, null);
        }

        @Test
        void givenValidTextComponent_whenCreateComponent_thenReturnStatusOk() throws Exception {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .active(false)
                                .text("New Component")
                                .moduleId(module.getId())
                                .build();
                Component component = Component.builder()
                                .id(0L)
                                .active(false)
                                .text("New Component")
                                .module(module)
                                .build();

                when(componentService.createComponent(componentDTO)).thenReturn(component);

                ResponseEntity<Component> response = componentController.createComponent(componentDTO, null, null);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(component, response.getBody());
                verify(componentService).createComponent(componentDTO);
        }

        @Test
        void givenValidImageComponent_whenCreateComponent_thenReturnStatusOk() throws Exception {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .active(false)
                                .moduleId(module.getId())
                                .build();
                Component component = Component.builder()
                                .id(0L)
                                .active(false)
                                .imagePath("imagePath")
                                .module(module)
                                .build();

                when(globalService.saveMedia(mockImage, null, "...", "..."))
                                .thenReturn(Map.of("imagePath", "imagePath"));
                when(componentService.createComponent(componentDTO)).thenReturn(component);

                ResponseEntity<Component> response = componentController.createComponent(componentDTO, mockImage, null);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(component, response.getBody());
                verify(componentService).createComponent(componentDTO);
        }

        @Test
        void givenValidVideoComponent_whenCreateComponent_thenReturnStatusOk() throws Exception {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .active(false)
                                .moduleId(module.getId())
                                .build();
                Component component = Component.builder()
                                .id(0L)
                                .active(false)
                                .videoPath("videoPath")
                                .module(module)
                                .build();

                when(globalService.saveMedia(null, mockVideo, "...", "..."))
                                .thenReturn(Map.of("videoPath", "videoPath"));
                when(componentService.createComponent(componentDTO)).thenReturn(component);

                ResponseEntity<Component> response = componentController.createComponent(componentDTO, null, mockVideo);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(component, response.getBody());
                verify(componentService).createComponent(componentDTO);
        }

        @Test
        void givenValidComponent_whenUpdateComponent_thenReturnStatusOk() throws Exception {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .id(1L)
                                .active(true)
                                .text("Updated Component")
                                .moduleId(module.getId())
                                .build();
                Component updatedComponent = Component.builder()
                                .id(1L)
                                .active(true)
                                .text("Updated Component")
                                .module(module)
                                .build();

                when(globalService.saveMedia(mockImage, mockVideo, "...", "...")).thenReturn(Map.of());
                when(componentService.updateComponent(componentDTO)).thenReturn(updatedComponent);

                ResponseEntity<Component> response = componentController.updateComponent(componentDTO, mockImage,
                                mockVideo);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(updatedComponent, response.getBody());
                verify(componentService).updateComponent(componentDTO);
        }

        @Test
        void givenValidFiles_whenCreateComponentMedia_thenReturnMediaPaths() throws Exception {
                Map<String, String> mediaPaths = Map.of("imagePath", "imagePath", "videoPath", "videoPath");
                when(globalService.saveMedia(mockImage, mockVideo, componentController.uploadDirImage,
                                componentController.uploadDirVideo))
                                .thenReturn(mediaPaths);

                ResponseEntity<Map<String, String>> response = componentController.createComponentMedia(mockImage,
                                mockVideo);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(mediaPaths, response.getBody());
                verify(globalService).saveMedia(mockImage, mockVideo, componentController.uploadDirImage,
                                componentController.uploadDirVideo);
        }

        @Test
        void givenValidModuleId_whenGetComponentsByModule_thenReturnComponents() {
                List<ComponentShowDTO> componentShowDTOs = Arrays.asList(
                                new ComponentShowDTO(0L, "Component 1", null, null, null, null),
                                new ComponentShowDTO(1L, "Component 2", null, null, null, null));

                when(componentService.getComponentsByModule(module.getId())).thenReturn(componentShowDTOs);

                ResponseEntity<List<ComponentShowDTO>> response = componentController
                                .getComponentsByModule(module.getId());

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(componentShowDTOs, response.getBody());
                verify(componentService).getComponentsByModule(module.getId());
        }

        @Test
        void givenInvalidModuleId_whenGetComponentsByModule_thenReturnNoContent() {
                when(componentService.getComponentsByModule(module.getId())).thenReturn(List.of());

                ResponseEntity<List<ComponentShowDTO>> response = componentController
                                .getComponentsByModule(module.getId());

                assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
                assertNull(response.getBody());
                verify(componentService).getComponentsByModule(module.getId());
        }

}

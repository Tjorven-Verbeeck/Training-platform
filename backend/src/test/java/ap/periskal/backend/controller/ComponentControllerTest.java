package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
                componentController = new ComponentController(componentService);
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
                                .textEnglish("New Component")
                                .moduleId(module.getId())
                                .build();
                Component component = Component.builder()
                                .id(0L)
                                .active(false)
                                .textEnglish("New Component")
                                .module(module)
                                .build();

                when(componentService.createComponent(componentDTO)).thenReturn(component);

                ResponseEntity<?> response = componentController.createComponent(componentDTO, null,
                                null, mockImage, mockImage, mockImage, mockImage, mockImage, mockImage);

                Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
                Component actualComponent = (Component) responseBody.get("component");

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(component, actualComponent);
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
                                .imagePathEnglish("imagePath")
                                .module(module)
                                .build();

                when(globalService.saveMedia(mockImage, null, "...", "...", null))
                                .thenReturn(Map.of("imagePath", "imagePath"));
                when(componentService.createComponent(componentDTO)).thenReturn(component);

                ResponseEntity<Map<String, Object>> response = componentController.createComponent(componentDTO,
                                mockImage, null, mockImage, mockImage, mockImage, mockImage, mockImage, mockImage);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());

                Component actualComponent = (Component) response.getBody().get("component");
                assertEquals(component, actualComponent);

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
                                .videoPathEnglish("videoPath")
                                .module(module)
                                .build();

                when(globalService.saveMedia(null, mockVideo, "...", "...", null))
                                .thenReturn(Map.of("videoPath", "videoPath"));
                when(componentService.createComponent(componentDTO)).thenReturn(component);

                ResponseEntity<Map<String, Object>> response = componentController.createComponent(componentDTO, null,
                                mockVideo, mockImage, mockImage, mockImage, mockImage, mockImage, mockImage);

                Component actualComponent = (Component) response.getBody().get("component");

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(component, actualComponent);
                verify(componentService).createComponent(componentDTO);
        }

        @Test
        void givenValidComponent_whenUpdateComponent_thenReturnStatusOk() throws Exception {
                ComponentDTO componentDTO = ComponentDTO.builder()
                                .id(1L)
                                .active(true)
                                .textEnglish("Updated Component")
                                .moduleId(module.getId())
                                .build();
                Component updatedComponent = Component.builder()
                                .id(1L)
                                .active(true)
                                .textEnglish("Updated Component")
                                .module(module)
                                .build();

                when(globalService.saveMedia(mockImage, mockVideo, "...", "...", null)).thenReturn(Map.of());
                when(componentService.updateComponent(componentDTO)).thenReturn(updatedComponent);

                ResponseEntity<Component> response = (ResponseEntity<Component>) componentController.updateComponent(componentDTO, mockImage,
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
                                componentController.uploadDirVideo, "English"))
                                .thenReturn(mediaPaths);

                ResponseEntity<Map<String, String>> response = (ResponseEntity<Map<String, String>>) componentController.createComponentMedia(mockImage,
                                mockVideo, mockImage, mockImage, mockImage, mockImage, mockImage, mockImage);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(mediaPaths, response.getBody());
                verify(globalService).saveMedia(mockImage, mockVideo, componentController.uploadDirImage,
                                componentController.uploadDirVideo, "English");
        }

        @Test
        void givenValidModuleId_whenGetComponentsByModule_thenReturnComponents() {
                List<ComponentShowDTO> componentShowDTOs = Arrays.asList(
                                new ComponentShowDTO(0L, "Component 1", null, null, null, null),
                                new ComponentShowDTO(1L, "Component 2", null, null, null, null));

                when(componentService.getComponentsByModule(module.getId(), "English")).thenReturn(componentShowDTOs);

                ResponseEntity<List<ComponentShowDTO>> response = (ResponseEntity<List<ComponentShowDTO>>) componentController
                                .getComponentsByModule(module.getId(), "English");

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(componentShowDTOs, response.getBody());
                verify(componentService).getComponentsByModule(module.getId(), "English");
        }

        @Test
        void givenInvalidModuleId_whenGetComponentsByModule_thenReturnNoContent() {
                when(componentService.getComponentsByModule(module.getId(), "English")).thenReturn(List.of());

                ResponseEntity<List<ComponentShowDTO>> response = (ResponseEntity<List<ComponentShowDTO>>) componentController
                                .getComponentsByModule(module.getId(), "English");

                assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
                assertNull(response.getBody());
                verify(componentService).getComponentsByModule(module.getId(), "English");
        }

        @Test
        void givenValidComponentId_whenGetComponent_thenReturnComponent() throws Exception {

                Long componentId = 1L;
                ComponentShowDTO componentShowDTO = new ComponentShowDTO(1L, "Component 1", "ImagePath", "VideoPath",
                                false, null);

                when(componentService.getComponent(componentId, "English")).thenReturn(componentShowDTO);

                ResponseEntity<ComponentShowDTO> response = (ResponseEntity<ComponentShowDTO>) componentController.getComponent(componentId, "English");

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(componentShowDTO, response.getBody());
                verify(componentService).getComponent(componentId, "English");
        }

        @Test
        void givenInvalidComponentId_whenGetComponent_thenReturnBadRequest() throws Exception {

                Long invalidComponentId = 999L;

                when(componentService.getComponent(invalidComponentId, "English"))
                                .thenThrow(new RuntimeException("Component not found"));

                ResponseEntity<ComponentShowDTO> response = (ResponseEntity<ComponentShowDTO>) componentController.getComponent(invalidComponentId,
                                "English");

                assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
                assertNull(response.getBody());
                verify(componentService).getComponent(invalidComponentId, "English");
        }

        @Test
        void givenErrorSavingMedia_whenCreateComponentMedia_thenReturnBadRequest() throws Exception {

                MultipartFile mockImage = Mockito.mock(MultipartFile.class);
                MultipartFile mockVideo = Mockito.mock(MultipartFile.class);

                when(globalService.saveMedia(mockImage, mockVideo, componentController.uploadDirImage,
                                componentController.uploadDirVideo, "English"))
                                .thenThrow(new RuntimeException("Error saving media"));

                ResponseEntity<Map<String, String>> response = (ResponseEntity<Map<String, String>>) componentController.createComponentMedia(mockImage,
                                mockVideo,
                                mockImage, mockVideo, mockImage, mockVideo, mockImage, mockVideo);

                assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
                assertNotNull(response.getBody());
                assertTrue(response.getBody().containsKey("error"));
                assertEquals("Error saving media: Error saving media", response.getBody().get("error"));
                verify(globalService).saveMedia(mockImage, mockVideo, componentController.uploadDirImage,
                                componentController.uploadDirVideo, "English");
        }

        @Test
        void givenErrorCreatingComponent_whenCreateComponent_thenReturnBadRequest() throws Exception {
                ComponentDTO mockComponentDTO = new ComponentDTO();
                mockComponentDTO.setTextEnglish("Test Component");

                MultipartFile mockImage = Mockito.mock(MultipartFile.class);
                MultipartFile mockVideo = Mockito.mock(MultipartFile.class);

                when(globalService.saveMedia(mockImage, mockVideo, componentController.uploadDirImage,
                                componentController.uploadDirVideo, "English"))
                                .thenThrow(new RuntimeException("Error saving media"));

                ResponseEntity<Map<String, Object>> response = componentController.createComponent(
                                mockComponentDTO, mockImage, mockVideo, mockImage, mockVideo, mockImage, mockVideo,
                                mockImage, mockVideo);

                assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
                assertNotNull(response.getBody());
                assertTrue(response.getBody().containsKey("error"));
                assertEquals("Error creating component: Error saving media", response.getBody().get("error"));

                verify(globalService).saveMedia(mockImage, mockVideo, componentController.uploadDirImage,
                                componentController.uploadDirVideo, "English");
        }

}

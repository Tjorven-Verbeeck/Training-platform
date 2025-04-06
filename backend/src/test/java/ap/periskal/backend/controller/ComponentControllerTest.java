package ap.periskal.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.dto.EditComponentDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
import ap.periskal.backend.service.ComponentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import ap.periskal.backend.dto.ComponentShowAdminDTO;

public class ComponentControllerTest {

        private MockMvc mockMvc;
        private ComponentService componentService;
        private static final ObjectMapper objectMapper = new ObjectMapper();

        @BeforeEach
        public void setUp() {
                componentService = mock(ComponentService.class);
                ComponentController componentController = new ComponentController(componentService);
                mockMvc = MockMvcBuilders.standaloneSetup(componentController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                                .addPlaceholderValue("upload.dir", "test-dir")
                                .build();
        }

        // region POST Tests

        @Test
        void givenValidComponent_whenCreateComponent_thenReturnsComponent() throws Exception {
                ComponentDTO componentDTO = createComponentDTO(null, false, "New Component", 1L);
                when(componentService.createComponent(any(ComponentDTO.class))).thenReturn(componentDTO);
                String componentJson = objectMapper.writeValueAsString(componentDTO);
                MockMultipartFile componentPart = new MockMultipartFile("component", "component.json",
                                "application/json",
                                componentJson.getBytes());

                ResultActions result = mockMvc.perform(multipart("/component/create")
                                .file(componentPart)
                                .contentType(MediaType.MULTIPART_FORM_DATA));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.component.textEnglish").value("New Component"))
                                .andExpect(jsonPath("$.component.moduleId").value(1));
                verify(componentService).createComponent(any(ComponentDTO.class));
        }

        @Test
        void givenValidFiles_whenCreateComponentMedia_thenReturnsMediaPaths() throws Exception {
                Map<String, String> mediaPaths = Map.of("imagePathEnglish", "path/to/english/image.jpg");
                MockMultipartFile imageFileEnglish = new MockMultipartFile("imageFileEnglish", "image.jpg",
                                "image/jpeg",
                                "imageContent".getBytes());
                when(componentService.saveComponentMedia(eq(imageFileEnglish), isNull(), isNull(), isNull(), isNull(),
                                isNull(),
                                isNull(), isNull())).thenReturn(mediaPaths);

                ResultActions result = mockMvc.perform(multipart("/component")
                                .file(imageFileEnglish)
                                .contentType(MediaType.MULTIPART_FORM_DATA));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.imagePathEnglish").value("path/to/english/image.jpg"));
                verify(componentService).saveComponentMedia(eq(imageFileEnglish), isNull(), isNull(), isNull(),
                                isNull(),
                                isNull(), isNull(), isNull());
        }

        // endregion
        // region PUT Tests

        /////////////////////////////////////////////////////
        @Test
        void givenValidComponentAndFiles_whenUpdateComponent_thenReturnsUpdatedComponent() throws Exception {
                ComponentDTO componentDTO = createComponentDTO(1L, true, "Updated Component", 1L);
                when(componentService.updateComponent(any(ComponentDTO.class))).thenReturn(componentDTO);
                String componentJson = objectMapper.writeValueAsString(componentDTO);
                MockMultipartFile componentPart = new MockMultipartFile("component", "component.json",
                                "application/json",
                                componentJson.getBytes());
                MockMultipartFile imageFile = new MockMultipartFile("imageFile", "image.jpg", "image/jpeg",
                                "imageContent".getBytes());
                // MockMultipartFile videoFile = new MockMultipartFile("videoFile", "video.mp4",
                // "video/mp4",
                // "videoContent".getBytes());

                ResultActions result = mockMvc.perform(multipart(HttpMethod.PUT, "/component")
                                .file(componentPart)
                                .file(imageFile)
                                // .file(videoFile)
                                .contentType(MediaType.MULTIPART_FORM_DATA));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.textEnglish").value("Updated Component"))
                                // .andExpect(jsonPath("$.imagePathEnglish",
                                // "/projectSoftware/component/image/image.jpg"))
                                .andExpect(jsonPath("$.active").value(true))
                                .andExpect(jsonPath("$.moduleId").value(1));
                verify(componentService).updateComponent(any(ComponentDTO.class));
        }

        @Test
        void givenInvalidComponentId_whenUpdateComponent_thenReturnsNotFound() throws Exception {
                ComponentDTO componentDTO = createComponentDTO(999L, true, "Nonexistent Component", 1L);
                String errorMessage = "Component not found with id: 999";
                when(componentService.updateComponent(any(ComponentDTO.class)))
                                .thenThrow(new ComponentNotFoundException(errorMessage));
                String componentJson = objectMapper.writeValueAsString(componentDTO);
                MockMultipartFile componentPart = new MockMultipartFile("component", "component.json",
                                "application/json",
                                componentJson.getBytes());

                ResultActions result = mockMvc.perform(multipart(HttpMethod.PUT, "/component")
                                .file(componentPart)
                                .contentType(MediaType.MULTIPART_FORM_DATA));

                result.andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value(errorMessage))
                                .andExpect(jsonPath("$.statusCode").value(404));
                verify(componentService).updateComponent(any(ComponentDTO.class));
        }

        // endregion
        // region GET Tests

        @Test
        void givenValidModuleId_whenGetActiveComponentsByModule_thenReturnsComponents()
                        throws Exception {
                List<ComponentShowDTO> components = List.of(
                                createComponentShowDTO(1L, "Component 1", true, null, null, null),
                                createComponentShowDTO(2L, "Component 2", true, null, null, null));
                when(componentService.getActiveComponentsByModule(1L,
                                "en")).thenReturn(components);

                ResultActions result = mockMvc.perform(get("/component/active/1")
                                .header("Accept-Language", "en"));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$[0].id").value(1))
                                .andExpect(jsonPath("$[0].text").value("Component 1"))
                                .andExpect(jsonPath("$[1].id").value(2))
                                .andExpect(jsonPath("$[1].text").value("Component 2"));
                verify(componentService).getActiveComponentsByModule(1L, "en");
        }

        @Test
        void givenInvalidModuleId_whenGetActiveComponentsByModule_thenReturnsNotFound()
                        throws Exception {
                Long invalidModuleId = 999L;
                String errorMessage = "No components found for module ID: " +
                                invalidModuleId;
                when(componentService.getActiveComponentsByModule(invalidModuleId,
                                "en")).thenThrow(new ComponentNotFoundException(errorMessage));

                ResultActions result = mockMvc.perform(get("/component/active/{id}",
                                invalidModuleId)
                                .header("Accept-Language", "en"));

                result.andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value(errorMessage))
                                .andExpect(jsonPath("$.statusCode").value(404));
                verify(componentService).getActiveComponentsByModule(invalidModuleId, "en");
        }

        @Test
        void givenValidModuleId_whenGetComponentsByModule_thenReturnsComponents() throws Exception {
                Long id = 1L;
                List<ComponentShowAdminDTO> components = List.of(
                                createComponentShowAdminDTO(1L, "Component 1", "Component 1", "Component 1",
                                                "Component 1", true, null, null, null, null, null, 1L),
                                createComponentShowAdminDTO(2L, "Component 2", "Component 2", "Component 2",
                                                "Component 2", true, null, null, null, null, null, 1L));
                when(componentService.getComponentsByModule(1L)).thenReturn(components);

                ResultActions result = mockMvc.perform(get("/component/all/{id}", id));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$[0].id").value(1))
                                .andExpect(jsonPath("$[0].textEnglish").value("Component 1"))
                                .andExpect(jsonPath("$[1].id").value(2))
                                .andExpect(jsonPath("$[1].textEnglish").value("Component 2"));
                verify(componentService).getComponentsByModule(1L);
        }

        @Test
        void givenInvalidModuleId_whenGetComponentsByModule_thenReturnsNotFound()
                        throws Exception {
                Long invalidModuleId = 999L;
                String errorMessage = "No components found for module ID: " +
                                invalidModuleId;
                when(componentService.getComponentsByModule(invalidModuleId))
                                .thenThrow(new ComponentNotFoundException(errorMessage));

                ResultActions result = mockMvc.perform(get("/component/all/{id}",
                                invalidModuleId)
                                .header("Accept-Language", "en"));

                result.andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value(errorMessage))
                                .andExpect(jsonPath("$.statusCode").value(404));
                verify(componentService).getComponentsByModule(invalidModuleId);
        }

        @Test
        void givenValidComponentId_whenGetComponent_thenReturnsComponent() throws Exception {
                EditComponentDTO component = createEditComponentDTO(1L, "Component 1", null, null, null, false, null,
                                null, null, null, null, null, null, null, null, 100L);
                when(componentService.getComponent(1L)).thenReturn(component);

                ResultActions result = mockMvc.perform(get("/component/1")
                                .header("Accept-Language", "en"));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.textEnglish").value("Component 1"))
                                .andExpect(jsonPath("$.moduleId").value(100));
                verify(componentService).getComponent(1L);
        }

        @Test
        void givenInvalidComponentId_whenGetComponent_thenReturnsNotFound() throws Exception {
                Long invalidComponentId = 999L;
                String errorMessage = "Component not found with id " + invalidComponentId;
                when(componentService.getComponent(invalidComponentId))
                                .thenThrow(new ComponentNotFoundException(errorMessage));

                ResultActions result = mockMvc.perform(get("/component/{id}", invalidComponentId)
                                .header("Accept-Language", "en"));

                result.andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value(errorMessage))
                                .andExpect(jsonPath("$.statusCode").value(404));
                verify(componentService).getComponent(invalidComponentId);
        }

        // endregion
        // region Helper Methods

        private ComponentDTO createComponentDTO(Long id, boolean active, String textEnglish, Long moduleId) {
                return ComponentDTO.builder()
                                .id(id)
                                .active(active)
                                .textEnglish(textEnglish)
                                .moduleId(moduleId)
                                .build();
        }

        private ComponentShowDTO createComponentShowDTO(Long id, String text, Boolean active, String mediaType,
                        String base64Media, Long moduleId) {
                return ComponentShowDTO.builder()
                                .id(id)
                                .text(text)
                                .active(active)
                                .mediaType(mediaType)
                                .base64Media(base64Media)
                                .moduleId(moduleId)
                                .build();
        }

        private ComponentShowAdminDTO createComponentShowAdminDTO(Long id, String textEnglish, String textDutch,
                        String textGerman, String textFrench, Boolean active, String mediaType,
                        String base64MediaEnglish, String base64MediaDutch, String base64MediaGerman,
                        String base64MediaFrench, Long moduleId) {
                return ComponentShowAdminDTO.builder()
                                .id(id)
                                .textEnglish(textEnglish)
                                .textDutch(textDutch)
                                .textGerman(textGerman)
                                .textFrench(textFrench)
                                .active(active)
                                .mediaType(mediaType)
                                .base64MediaEnglish(base64MediaEnglish)
                                .base64MediaDutch(base64MediaDutch)
                                .base64MediaGerman(base64MediaGerman)
                                .base64MediaFrench(base64MediaFrench)
                                .moduleId(moduleId)
                                .build();
        }

        private EditComponentDTO createEditComponentDTO(Long id, String textEnglish, String textDutch,
                        String textGerman, String textFrench, Boolean active, String mediaType,
                        String base64MediaEnglish, String base64MediaDutch, String base64MediaGerman,
                        String base64MediaFrench, String imagePathEnglish, String imagePathDutch,
                        String imagePathGerman,
                        String imagePathFrench, Long moduleId) {
                return EditComponentDTO.builder()
                                .id(id)
                                .textEnglish(textEnglish)
                                .textDutch(textDutch)
                                .textGerman(textGerman)
                                .textFrench(textFrench)
                                .active(active)
                                .mediaType(mediaType)
                                .base64MediaEnglish(base64MediaEnglish)
                                .base64MediaDutch(base64MediaDutch)
                                .base64MediaGerman(base64MediaGerman)
                                .base64MediaFrench(base64MediaFrench)
                                .imagePathEnglish(imagePathEnglish)
                                .imagePathDutch(imagePathDutch)
                                .base64MediaGerman(base64MediaGerman)
                                .imagePathFrench(imagePathFrench)
                                .moduleId(moduleId)
                                .build();
        }
        // endregion
}
package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.security.Principal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowAdminDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
import ap.periskal.backend.model.VideoStream;
import ap.periskal.backend.service.ComponentService;
import com.fasterxml.jackson.databind.ObjectMapper;

class ComponentControllerTest {

        private MockMvc mockMvc;
        private ComponentService componentService;
        private static final ObjectMapper objectMapper = new ObjectMapper();

        @BeforeEach
        void setUp() {
                componentService = mock(ComponentService.class);
                ComponentController componentController = new ComponentController(componentService);
                mockMvc = MockMvcBuilders.standaloneSetup(componentController)
                                .setControllerAdvice(new GlobalExceptionHandler())
                                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                                .addPlaceholderValue("upload.dir/component/video", "test-dir")
                                .build();
        }

        // region POST Tests

        @Test
        void givenValidComponent_whenCreateComponent_thenReturnsComponent() throws Exception {
                ComponentDTO componentDTO = createComponentDTO(null, true, "New Component", 1L);
                when(componentService.createComponent(any(ComponentDTO.class), anyMap(), anyMap()))
                                .thenReturn(componentDTO);
                String componentJson = objectMapper.writeValueAsString(componentDTO);
                MockMultipartFile componentPart = new MockMultipartFile("component", "component.json",
                                "application/json", componentJson.getBytes());

                ResultActions result = mockMvc.perform(multipart("/component")
                                .file(componentPart)
                                .contentType(MediaType.MULTIPART_FORM_DATA));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.textEnglish").value("New Component"))
                                .andExpect(jsonPath("$.moduleId").value(1));
                verify(componentService).createComponent(any(ComponentDTO.class), anyMap(), anyMap());
        }

        @Test
        void givenValidComponentWithMedia_whenCreateComponent_thenReturnsComponent() throws Exception {
                ComponentDTO componentDTO = createComponentDTO(null, true, "New Component", 1L);
                when(componentService.createComponent(any(ComponentDTO.class), anyMap(), anyMap()))
                                .thenReturn(componentDTO);
                String componentJson = objectMapper.writeValueAsString(componentDTO);
                MockMultipartFile componentPart = new MockMultipartFile("component", "component.json",
                                "application/json", componentJson.getBytes());
                MockMultipartFile imageFileEnglish = new MockMultipartFile("componentImagesEnglish", "image.jpg",
                                "image/jpeg", "imageContent".getBytes());
                MockMultipartFile videoFileEnglish = new MockMultipartFile("videoFileEnglish", "video.mp4",
                                "video/mp4", "videoContent".getBytes());

                ResultActions result = mockMvc.perform(multipart("/component")
                                .file(componentPart)
                                .file(imageFileEnglish)
                                .file(videoFileEnglish)
                                .contentType(MediaType.MULTIPART_FORM_DATA));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.textEnglish").value("New Component"))
                                .andExpect(jsonPath("$.moduleId").value(1));
                verify(componentService).createComponent(any(ComponentDTO.class), anyMap(), anyMap());
        }

        // endregion
        // region PUT Tests

        @Test
        void givenValidComponentAndFiles_whenUpdateComponent_thenReturnsUpdatedComponent() throws Exception {
                ComponentDTO componentDTO = createComponentDTO(1L, true, "Updated Component", 1L);
                when(componentService.updateComponent(any(ComponentDTO.class), anyMap(), anyMap()))
                                .thenReturn(componentDTO);
                String componentJson = objectMapper.writeValueAsString(componentDTO);
                MockMultipartFile componentPart = new MockMultipartFile("component", "component.json",
                                "application/json", componentJson.getBytes());

                ResultActions result = mockMvc.perform(multipart(HttpMethod.PUT, "/component")
                                .file(componentPart)
                                .contentType(MediaType.MULTIPART_FORM_DATA));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.textEnglish").value("Updated Component"))
                                .andExpect(jsonPath("$.active").value(true))
                                .andExpect(jsonPath("$.moduleId").value(1));
                verify(componentService).updateComponent(any(ComponentDTO.class), anyMap(), anyMap());
        }

        @Test
        void givenValidComponentWithMedia_whenUpdateComponent_thenReturnsUpdatedComponent() throws Exception {
                ComponentDTO componentDTO = createComponentDTO(1L, true, "Updated Component", 1L);
                when(componentService.updateComponent(any(ComponentDTO.class), anyMap(), anyMap()))
                                .thenReturn(componentDTO);
                String componentJson = objectMapper.writeValueAsString(componentDTO);
                MockMultipartFile componentPart = new MockMultipartFile("component", "component.json",
                                "application/json", componentJson.getBytes());
                MockMultipartFile imageFileDutch = new MockMultipartFile("componentImagesDutch", "image.jpg",
                                "image/jpeg", "imageContent".getBytes());
                MockMultipartFile videoFileDutch = new MockMultipartFile("videoFileDutch", "video.mp4",
                                "video/mp4", "videoContent".getBytes());

                ResultActions result = mockMvc.perform(multipart(HttpMethod.PUT, "/component")
                                .file(componentPart)
                                .file(imageFileDutch)
                                .file(videoFileDutch)
                                .contentType(MediaType.MULTIPART_FORM_DATA));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.textEnglish").value("Updated Component"))
                                .andExpect(jsonPath("$.active").value(true))
                                .andExpect(jsonPath("$.moduleId").value(1));
                verify(componentService).updateComponent(any(ComponentDTO.class), anyMap(), anyMap());
        }

        @Test
        void givenInvalidComponentId_whenUpdateComponent_thenReturnsNotFound() throws Exception {
                ComponentDTO componentDTO = createComponentDTO(999L, true, "Nonexistent Component", 1L);
                String errorMessage = "Component not found with ID: 999";
                when(componentService.updateComponent(any(ComponentDTO.class), anyMap(), anyMap()))
                                .thenThrow(new ComponentNotFoundException(errorMessage));
                String componentJson = objectMapper.writeValueAsString(componentDTO);
                MockMultipartFile componentPart = new MockMultipartFile("component", "component.json",
                                "application/json", componentJson.getBytes());

                ResultActions result = mockMvc.perform(multipart(HttpMethod.PUT, "/component")
                                .file(componentPart)
                                .contentType(MediaType.MULTIPART_FORM_DATA));

                result.andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value(errorMessage))
                                .andExpect(jsonPath("$.statusCode").value(404));
                verify(componentService).updateComponent(any(ComponentDTO.class), anyMap(), anyMap());
        }

        // endregion
        // region GET Tests

        @Test
        void givenValidModuleId_whenGetActiveComponentsByModule_thenReturnsComponents() throws Exception {
                List<ComponentShowDTO> components = List.of(
                                createComponentShowDTO(1L, "Component 1", true, null, null, 1L),
                                createComponentShowDTO(2L, "Component 2", true, null, null, 1L));
                when(componentService.getActiveComponentsByModule(1L, "en")).thenReturn(components);

                Principal mockPrincipal = () -> "testUser";

                ResultActions result = mockMvc.perform(get("/component/active/1")
                                .header("Accept-Language", "en")
                                .principal(mockPrincipal));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$[0].id").value(1))
                                .andExpect(jsonPath("$[0].text").value("Component 1"))
                                .andExpect(jsonPath("$[1].id").value(2))
                                .andExpect(jsonPath("$[1].text").value("Component 2"));
                verify(componentService).getActiveComponentsByModule(1L, "en");
        }

        @Test
        void givenValidModuleId_whenGetComponentsByModule_thenReturnsComponents() throws Exception {
                Long id = 1L;
                List<ComponentShowAdminDTO> components = List.of(
                                createComponentShowAdminDTO(1L, "Component 1", "Component 1 NL", "Component 1 DE",
                                                "Component 1 FR",
                                                true, null, null, null, null, null, 1L),
                                createComponentShowAdminDTO(2L, "Component 2", "Component 2 NL", "Component 2 DE",
                                                "Component 2 FR",
                                                true, null, null, null, null, null, 1L));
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
        void givenInvalidModuleId_whenGetComponentsByModule_thenReturnsNotFound() throws Exception {
                Long invalidModuleId = 999L;
                String errorMessage = "No components found for module ID: " + invalidModuleId;
                when(componentService.getComponentsByModule(invalidModuleId))
                                .thenThrow(new ComponentNotFoundException(errorMessage));

                ResultActions result = mockMvc.perform(get("/component/all/{id}", invalidModuleId));

                result.andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value(errorMessage))
                                .andExpect(jsonPath("$.statusCode").value(404));
                verify(componentService).getComponentsByModule(invalidModuleId);
        }

        @Test
        void givenValidComponentId_whenGetComponent_thenReturnsComponent() throws Exception {
                ComponentShowAdminDTO component = createComponentShowAdminDTO(1L, "Component 1", "Component 1 NL",
                                "Component 1 DE", "Component 1 FR", true, null, null, null, null, null, 1L);
                when(componentService.getComponent(1L)).thenReturn(component);

                ResultActions result = mockMvc.perform(get("/component/1")
                                .header("Accept-Language", "en"));

                result.andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.textEnglish").value("Component 1"))
                                .andExpect(jsonPath("$.moduleId").value(1));
                verify(componentService).getComponent(1L);
        }

        @Test
        void givenInvalidComponentId_whenGetComponent_thenReturnsNotFound() throws Exception {
                Long invalidComponentId = 999L;
                String errorMessage = "Component not found with ID: " + invalidComponentId;
                when(componentService.getComponent(invalidComponentId))
                                .thenThrow(new ComponentNotFoundException(errorMessage));

                ResultActions result = mockMvc.perform(get("/component/{id}", invalidComponentId)
                                .header("Accept-Language", "en"));

                result.andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.message").value(errorMessage))
                                .andExpect(jsonPath("$.statusCode").value(404));
                verify(componentService).getComponent(invalidComponentId);
        }

        @Test
        void givenRangeHeader_whenStreamVideo_thenReturnsPartialContent() throws Exception {

                Long componentId = 1L;
                String lang = "en";
                String rangeHeader = "bytes=0-1023";
                byte[] videoBytes = new byte[1024];

                StreamingResponseBody body = outputStream -> {
                        outputStream.write(videoBytes);
                        outputStream.flush();
                };

                VideoStream videoStream = new VideoStream(
                                body,
                                videoBytes.length,
                                0,
                                1023,
                                5000,
                                MediaType.valueOf("video/mp4"));

                when(componentService.streamVideo(componentId, lang, rangeHeader)).thenReturn(videoStream);

                MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/component/{id}/video", componentId)
                                .param("lang", lang)
                                .header(HttpHeaders.RANGE, rangeHeader))
                                .andReturn();

                MockHttpServletResponse response = result.getResponse();

                assertEquals(HttpStatus.PARTIAL_CONTENT.value(), response.getStatus());
                assertEquals("video/mp4", response.getContentType());
                assertEquals("bytes 0-1023/5000", response.getHeader(HttpHeaders.CONTENT_RANGE));
                assertEquals("1024", response.getHeader(HttpHeaders.CONTENT_LENGTH));
        }

        @Test
        void givenNoRangeHeader_whenStreamVideo_thenReturnsFullContent() throws Exception {

                Long componentId = 1L;
                String lang = "en";
                byte[] videoBytes = new byte[5000];

                StreamingResponseBody body = outputStream -> {
                        outputStream.write(videoBytes);
                        outputStream.flush();
                };

                VideoStream videoStream = new VideoStream(
                                body,
                                videoBytes.length,
                                0,
                                4999,
                                5000,
                                MediaType.valueOf("video/mp4"));

                when(componentService.streamVideo(componentId, lang, null)).thenReturn(videoStream);

                MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/component/{id}/video", componentId)
                                .param("lang", lang))
                                .andReturn();

                MockHttpServletResponse response = result.getResponse();

                assertEquals(HttpStatus.OK.value(), response.getStatus());
                assertEquals("video/mp4", response.getContentType());
                assertEquals("5000", response.getHeader(HttpHeaders.CONTENT_LENGTH));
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

        // endregion
}
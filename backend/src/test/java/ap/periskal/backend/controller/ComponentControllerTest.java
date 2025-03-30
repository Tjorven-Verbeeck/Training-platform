package ap.periskal.backend.controller;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
import ap.periskal.backend.exception.GlobalExceptionHandler;
import ap.periskal.backend.service.ComponentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class ComponentControllerTest {

    private MockMvc mockMvc;
    private ComponentService componentService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {
        componentService = Mockito.mock(ComponentService.class);
        ComponentController componentController = new ComponentController(componentService);

        mockMvc = MockMvcBuilders.standaloneSetup(componentController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .addPlaceholderValue("upload.dir", "test-dir")
                .build();
    }

    @Test
    void givenValidComponent_whenCreateComponent_thenReturnStatusOk() throws Exception {
        ComponentDTO componentDTO = ComponentDTO.builder()
                .active(false)
                .textEnglish("New Component")
                .moduleId(1L)
                .build();
        when(componentService.createComponent(any(ComponentDTO.class))).thenReturn(componentDTO);
        String componentJson = objectMapper.writeValueAsString(componentDTO);
        MockMultipartFile componentPart = new MockMultipartFile(
                "component",
                "component.json",
                "application/json",
                componentJson.getBytes());

        ResultActions resultActions = mockMvc.perform(multipart("/component/create")
                .file(componentPart)
                .contentType(MediaType.MULTIPART_FORM_DATA));

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.component.textEnglish").value("New Component"));
    }

    @Test
    void givenValidModuleId_whenGetComponentsByModule_thenReturnComponents() throws Exception {
        List<ComponentShowDTO> components = List.of(
                new ComponentShowDTO(1L, "Component 1", null, null, null, null),
                new ComponentShowDTO(2L, "Component 2", null, null, null, null));
        when(componentService.getComponentsByModule(1L, "en")).thenReturn(components);

        ResultActions resultActions = mockMvc.perform(get("/component/all/1")
                .header("Accept-Language", "en"));

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("Component 1"))
                .andExpect(jsonPath("$[1].text").value("Component 2"));
    }

    @Test
    void givenInvalidModuleId_whenGetComponentsByModule_thenReturnNotFound() throws Exception {
        when(componentService.getComponentsByModule(999L, "en"))
                .thenThrow(new ComponentNotFoundException("No components found for module ID: 999"));

        ResultActions resultActions = mockMvc.perform(get("/component/all/999")
                .header("Accept-Language", "en"));

        resultActions
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No components found for module ID: 999"))
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    void givenValidComponentId_whenGetComponent_thenReturnComponent() throws Exception {
        ComponentShowDTO component = ComponentShowDTO.builder()
                .id(1L)
                .text("Component 1")
                .active(false)
                .mediaType("image/jpeg")
                .base64Media("data:image/jpeg;base64,exampleBase64String")
                .moduleId(100L)
                .build();
        when(componentService.getComponent(1L, "en")).thenReturn(component);

        ResultActions resultActions = mockMvc.perform(get("/component/1")
                .header("Accept-Language", "en"));

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("Component 1"))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.mediaType").value("image/jpeg"))
                .andExpect(jsonPath("$.base64Media").value("data:image/jpeg;base64,exampleBase64String"))
                .andExpect(jsonPath("$.moduleId").value(100));
    }

    @Test
    void givenInvalidComponentId_whenGetComponent_thenReturnNotFound() throws Exception {
        when(componentService.getComponent(999L, "en"))
                .thenThrow(new ComponentNotFoundException("Component not found with id 999"));

        ResultActions resultActions = mockMvc.perform(get("/component/999")
                .header("Accept-Language", "en"));

        resultActions
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Component not found with id 999"))
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    void givenValidFiles_whenCreateComponentMedia_thenReturnMediaPaths() throws Exception {
        Map<String, String> mediaPaths = Map.of("imagePathEnglish", "path/to/english/image.jpg");
        MockMultipartFile imageFileEnglish = new MockMultipartFile(
                "imageFileEnglish", "image.jpg", "image/jpeg", "imageContent".getBytes());
        when(componentService.saveComponentMedia(
                eq(imageFileEnglish), isNull(), isNull(), isNull(),
                isNull(), isNull(), isNull(), isNull())).thenReturn(mediaPaths);

        ResultActions resultActions = mockMvc.perform(multipart("/component")
                .file(imageFileEnglish)
                .contentType(MediaType.MULTIPART_FORM_DATA));

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imagePathEnglish").value("path/to/english/image.jpg"));
        verify(componentService).saveComponentMedia(
                eq(imageFileEnglish), isNull(), isNull(), isNull(),
                isNull(), isNull(), isNull(), isNull());
    }
}
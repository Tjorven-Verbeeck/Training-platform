package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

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

public class ComponentControllerTest {

    private ComponentController componentController;
    private ComponentService componentService;
    private MultipartFile mockImage;
    private MultipartFile mockVideo;
    private Training training;
    private Module module;

    // @BeforeEach
    // public void setUp() {
    //     componentService = Mockito.mock(ComponentService.class);
    //     componentController = new ComponentController(componentService);
    //     mockImage = Mockito.mock(MultipartFile.class);
    //     mockVideo = Mockito.mock(MultipartFile.class);
    //     training = new Training(0L, false, "New Training", "Description of new training", "", null);
    //     module = new Module(0L, false, "New Module", "Description of new module", training, null);
    // }

    // @Test
    // void givenValidTextComponent_whenCreateComponent_thenReturnStatusOk() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "New Component", "", "", module);
    //     Component component = new Component(0L, false, "New Module", "", "", module);

    //     when(componentService.createComponent(componentDTO, null, null)).thenReturn(component);

    //     ResponseEntity<Component> response = componentController.createComponent(componentDTO, null, null);

    //     assertEquals(HttpStatus.OK, response.getStatusCode());
    //     assertNotNull(response.getBody());
    //     assertEquals(component, response.getBody());
    //     verify(componentService).createComponent(componentDTO, null, null);
    // }

    // @Test
    // void givenValidImageComponent_whenCreateComponent_thenReturnStatusOk() throws Exception {
    //     Component component = new Component(0L, false, "", "", "", module);

    //     when(componentService.createComponent(null, mockImage, null)).thenReturn(component);

    //     ResponseEntity<Component> response = componentController.createComponent(null, mockImage, null);

    //     assertEquals(HttpStatus.OK, response.getStatusCode());
    //     assertNotNull(response.getBody());
    //     assertEquals(component, response.getBody());
    //     verify(componentService).createComponent(null, mockImage, null);
    // }

    // @Test
    // void givenValidVideoComponent_whenCreateComponent_thenReturnStatusOk() throws Exception {
    //     Component component = new Component(0L, false, "", "", "", module);

    //     when(componentService.createComponent(null, null, mockVideo)).thenReturn(component);

    //     ResponseEntity<Component> response = componentController.createComponent(null, null, mockVideo);

    //     assertEquals(HttpStatus.OK, response.getStatusCode());
    //     assertNotNull(response.getBody());
    //     assertEquals(component, response.getBody());
    //     verify(componentService).createComponent(null, null, mockVideo);
    // }

    // @Test
    // void givenValidTextImageComponent_whenCreateComponent_thenReturnStatusOk() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "New Component", "", "", module);
    //     Component component = new Component(0L, false, "New Component", "", "", module);

    //     when(componentService.createComponent(componentDTO, mockImage, null)).thenReturn(component);

    //     ResponseEntity<Component> response = componentController.createComponent(componentDTO, mockImage, null);

    //     assertEquals(HttpStatus.OK, response.getStatusCode());
    //     assertNotNull(response.getBody());
    //     assertEquals(component, response.getBody());
    //     verify(componentService).createComponent(componentDTO, mockImage, null);
    // }

    // @Test
    // void givenValidTextVideoComponent_whenCreateComponent_thenReturnStatusOk() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "New Component", "", "", module);
    //     Component component = new Component(0L, false, "New Component", "", "", module);

    //     when(componentService.createComponent(componentDTO, null, mockVideo)).thenReturn(component);

    //     ResponseEntity<Component> response = componentController.createComponent(componentDTO, null, mockVideo);

    //     assertEquals(HttpStatus.OK, response.getStatusCode());
    //     assertNotNull(response.getBody());
    //     assertEquals(component, response.getBody());
    //     verify(componentService).createComponent(componentDTO, null, mockVideo);
    // }

    // @Test
    // void givenInValidImageVideoComponent_whenCreateComponent_thenReturnStatusBadRequest() throws Exception {
    //     when(componentService.createComponent(null, mockImage, mockVideo))
    //             .thenThrow(new IllegalArgumentException("A component cannot have an image aswell as a video"));

    //     ResponseEntity<Component> response = componentController.createComponent(null, mockImage, mockVideo);

    //     assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    //     assertNull(response.getBody());
    //     verify(componentService).createComponent(null, mockImage, mockVideo);
    // }

    // @Test
    // void givenValidModuleId_whenGetComponentsByModule_thenReturnComponents() {
    //     List<ComponentShowDTO> componentShowDTOs = Arrays.asList(new ComponentShowDTO(0L, "Component 1", null, null),
    //             new ComponentShowDTO(1L, "Component 2", null, null));

    //     when(componentService.getComponentsByModule(module.getId())).thenReturn(componentShowDTOs);

    //     ResponseEntity<List<ComponentShowDTO>> response = componentController.getComponentsByModule(module.getId());

    //     assertEquals(HttpStatus.OK, response.getStatusCode());
    //     assertNotNull(response.getBody());
    //     assertEquals(componentShowDTOs, response.getBody());
    //     verify(componentService).getComponentsByModule(module.getId());
    // }

    @Test
    void givenInvalidModuleId_whenGetComponentsByModule_thenReturnNoContent() {
        when(componentService.getComponentsByModule(module.getId())).thenReturn(List.of());

        ResponseEntity<List<ComponentShowDTO>> response = componentController.getComponentsByModule(module.getId());

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(componentService).getComponentsByModule(module.getId());
    }

}

package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.boot.test.context.SpringBootTest;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class ComponentServiceTest {
    private ComponentService componentService;
    private MultipartFile mockImage;
    private MultipartFile mockVideo;
    private Training training;
    private Module module;

    public ComponentServiceTest(ComponentService componentService) {
        this.componentService = componentService;
        mockImage = Mockito.mock(MultipartFile.class);
        mockVideo = Mockito.mock(MultipartFile.class);
        training = new Training(0L, false, "New Training", "Description of new training", "", null);
        module = new Module(0L, false, "New Module", "Description of new module", training, null);
    }

    @Test
    void givenValidTextComponent_whenCreateComponent_thenReturnComponent_service() throws Exception {
        ComponentDTO componentDTO = new ComponentDTO(false, "", "", "New Component", module);
        Component component = new Component(0L, false, "", "", "New Component", module);

        Component response = componentService.createComponent(componentDTO, null, null);

        assertEquals(component.getText(), response.getText());
        assertEquals(component.getImagePath(), response.getImagePath());
        assertEquals(component.getVideoPath(), response.getVideoPath());
        assertEquals(component.getActive(), response.getActive());
    }

    @Test
    void givenValidImageComponent_whenCreateComponent_thenReturnComponent_service() throws Exception {
        ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);
        Component component = new Component(0L, false, "", "/projectSoftware//component/imagetest-image.jpg", "", module);

        when(mockImage.getOriginalFilename()).thenReturn("test-image.jpg");
        when(mockImage.getBytes()).thenReturn("dummy image content".getBytes());
        when(mockImage.isEmpty()).thenReturn(false);

        Component response = componentService.createComponent(componentDTO, mockImage, null);

        assertNotNull(response.getImagePath());

        assertEquals(component.getText(), response.getText());
        assertEquals(component.getImagePath(), response.getImagePath());
        assertEquals(component.getVideoPath(), response.getVideoPath());
        assertEquals(component.getActive(), response.getActive());
    }

    @Test
    void givenInValidImageComponent_whenCreateComponent_thenReturnComponent_service() throws Exception {
        ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);

        when(mockImage.getOriginalFilename()).thenReturn("test-image.wrong");
        when(mockImage.getBytes()).thenReturn("dummy image content".getBytes());
        when(mockImage.isEmpty()).thenReturn(false);

        Exception response = assertThrows(Exception.class,
                () -> componentService.createComponent(componentDTO, mockImage, null));

        assertEquals("Invalid file type.", response.getMessage());
    }

    @Test
    void givenValidVideoComponent_whenCreateComponent_thenReturnComponent_service() throws Exception {
        ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);

        Component component = new Component(0L, false, "/projectSoftware//component/videotest-video.mp4", "", "", module);

        when(mockVideo.getOriginalFilename()).thenReturn("test-video.mp4");
        when(mockVideo.getBytes()).thenReturn("dummy video content".getBytes());
        when(mockVideo.isEmpty()).thenReturn(false);

        Component response = componentService.createComponent(componentDTO, null, mockVideo);

        assertNotNull(response.getVideoPath());

        assertEquals(component.getText(), response.getText());
        assertEquals(component.getImagePath(), response.getImagePath());
        assertEquals(component.getVideoPath(), response.getVideoPath());
        assertEquals(component.getActive(), response.getActive());
    }

    @Test
    void givenInValidVideoComponent_whenCreateComponent_thenReturnComponent_service() throws Exception {
        ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);

        when(mockVideo.getOriginalFilename()).thenReturn("test-video.wrong");
        when(mockVideo.getBytes()).thenReturn("dummy video content".getBytes());
        when(mockVideo.isEmpty()).thenReturn(false);

        Exception response = assertThrows(Exception.class,
                () -> componentService.createComponent(componentDTO, null, mockVideo));

        assertEquals("Invalid file type.", response.getMessage());
    }

    @Test
    void givenValidImageTextComponent_whenCreateComponent_thenReturnComponent_service() throws Exception {
        ComponentDTO componentDTO = new ComponentDTO(false, "", "", "New Component", module);
        Component component = new Component(0L, false, "", "/projectSoftware//component/imagetest-image.jpg", "New Component", module);

        when(mockImage.getOriginalFilename()).thenReturn("test-image.jpg");
        when(mockImage.getBytes()).thenReturn("dummy image content".getBytes());
        when(mockImage.isEmpty()).thenReturn(false);

        Component response = componentService.createComponent(componentDTO, mockImage, null);

        assertNotNull(response.getImagePath());

        assertEquals(component.getText(), response.getText());
        assertEquals(component.getImagePath(), response.getImagePath());
        assertEquals(component.getVideoPath(), response.getVideoPath());
        assertEquals(component.getActive(), response.getActive());
    }

    @Test
    void givenValidVideoTextComponent_whenCreateComponent_thenReturnComponent_service() throws Exception {
        ComponentDTO componentDTO = new ComponentDTO(false, "", "", "New Component", module);
        Component component = new Component(0L, false, "/projectSoftware//component/videotest-video.mp4", "", "New Component", module);

        when(mockVideo.getOriginalFilename()).thenReturn("test-video.mp4");
        when(mockVideo.getBytes()).thenReturn("dummy video content".getBytes());
        when(mockVideo.isEmpty()).thenReturn(false);

        Component response = componentService.createComponent(componentDTO, null, mockVideo);

        assertNotNull(response.getVideoPath());

        assertEquals(component.getText(), response.getText());
        assertEquals(component.getImagePath(), response.getImagePath());
        assertEquals(component.getVideoPath(), response.getVideoPath());
        assertEquals(component.getActive(), response.getActive());
    }

    @Test
    void givenInValidTextComponent_whenCreateComponent_thenReturnComponent_service() throws Exception {
        ComponentDTO componentDTO = new ComponentDTO(false, "", "", "New Component", null);

        IllegalArgumentException response = assertThrows(IllegalArgumentException.class,
                () -> componentService.createComponent(componentDTO, null, null));

        assertEquals("Component must be associated with a module", response.getMessage());
    }

    @Test
    void givenInValidVideoImageComponent_whenCreateComponent_thenReturnComponent_service() throws Exception {
        ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);

        when(mockVideo.getOriginalFilename()).thenReturn("test-video.mp4");
        when(mockVideo.getBytes()).thenReturn("dummy video content".getBytes());
        when(mockVideo.isEmpty()).thenReturn(false);
        when(mockImage.getOriginalFilename()).thenReturn("test-image.jpg");
        when(mockImage.getBytes()).thenReturn("dummy image content".getBytes());
        when(mockImage.isEmpty()).thenReturn(false);

        IllegalArgumentException response = assertThrows(IllegalArgumentException.class,
                () -> componentService.createComponent(componentDTO, mockImage, mockVideo));

        assertEquals("Module video and image cannot both be filled in at the same time", response.getMessage());
    }
}

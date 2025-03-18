package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.util.List;


import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;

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

  

    // @Test
    // void givenValidTextComponent_whenCreateComponent_thenReturnComponent() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "", "", "New Component", module);
    //     Component expectedComponent = new Component(0L, false, "", "", "New Component", module);

    //     Component response = componentService.createComponent(componentDTO, null, null);

    //     assertEquals(expectedComponent.getText(), response.getText());
    //     assertEquals(expectedComponent.getImagePath(), response.getImagePath());
    //     assertEquals(expectedComponent.getVideoPath(), response.getVideoPath());
    //     assertEquals(expectedComponent.getActive(), response.getActive());
    // }

    // @Test
    // void givenValidImageComponent_whenCreateComponent_thenReturnComponent() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);
    //     Component expectedComponent = new Component(0L, false, "", "/projectSoftware//component/imagetest-image.jpg",
    //             "", module);

    //     when(mockImage.getOriginalFilename()).thenReturn("test-image.jpg");
    //     when(mockImage.getBytes()).thenReturn("dummy image content".getBytes());
    //     when(mockImage.isEmpty()).thenReturn(false);

    //     Component response = componentService.createComponent(componentDTO, mockImage, null);

    //     assertNotNull(response.getImagePath());
    //     assertEquals(expectedComponent.getText(), response.getText());
    //     assertEquals(expectedComponent.getImagePath(), response.getImagePath());
    //     assertEquals(expectedComponent.getVideoPath(), response.getVideoPath());
    //     assertEquals(expectedComponent.getActive(), response.getActive());
    // }

    // @Test
    // void givenInvalidImageComponent_whenCreateComponent_thenThrowException() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);

    //     when(mockImage.getOriginalFilename()).thenReturn("test-image.wrong");
    //     when(mockImage.getBytes()).thenReturn("dummy image content".getBytes());
    //     when(mockImage.isEmpty()).thenReturn(false);

    //     Exception exception = assertThrows(Exception.class,
    //             () -> componentService.createComponent(componentDTO, mockImage, null));

    //     assertEquals("Invalid file type.", exception.getMessage());
    // }

    // @Test
    // void givenValidVideoComponent_whenCreateComponent_thenReturnComponent() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);
    //     Component expectedComponent = new Component(0L, false, "/projectSoftware//component/videotest-video.mp4", "",
    //             "", module);

    //     when(mockVideo.getOriginalFilename()).thenReturn("test-video.mp4");
    //     when(mockVideo.getBytes()).thenReturn("dummy video content".getBytes());
    //     when(mockVideo.isEmpty()).thenReturn(false);

    //     Component response = componentService.createComponent(componentDTO, null, mockVideo);

    //     assertNotNull(response.getVideoPath());
    //     assertEquals(expectedComponent.getText(), response.getText());
    //     assertEquals(expectedComponent.getImagePath(), response.getImagePath());
    //     assertEquals(expectedComponent.getVideoPath(), response.getVideoPath());
    //     assertEquals(expectedComponent.getActive(), response.getActive());
    // }

    // @Test
    // void givenInvalidVideoComponent_whenCreateComponent_thenThrowException() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);

    //     when(mockVideo.getOriginalFilename()).thenReturn("test-video.wrong");
    //     when(mockVideo.getBytes()).thenReturn("dummy video content".getBytes());
    //     when(mockVideo.isEmpty()).thenReturn(false);

    //     Exception exception = assertThrows(Exception.class,
    //             () -> componentService.createComponent(componentDTO, null, mockVideo));

    //     assertEquals("Invalid file type.", exception.getMessage());
    // }

    // @Test
    // void givenValidImageTextComponent_whenCreateComponent_thenReturnComponent() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "", "", "New Component", module);
    //     Component expectedComponent = new Component(0L, false, "", "/projectSoftware//component/imagetest-image.jpg",
    //             "New Component", module);

    //     when(mockImage.getOriginalFilename()).thenReturn("test-image.jpg");
    //     when(mockImage.getBytes()).thenReturn("dummy image content".getBytes());
    //     when(mockImage.isEmpty()).thenReturn(false);

    //     Component response = componentService.createComponent(componentDTO, mockImage, null);

    //     assertNotNull(response.getImagePath());
    //     assertEquals(expectedComponent.getText(), response.getText());
    //     assertEquals(expectedComponent.getImagePath(), response.getImagePath());
    //     assertEquals(expectedComponent.getVideoPath(), response.getVideoPath());
    //     assertEquals(expectedComponent.getActive(), response.getActive());
    // }

    // @Test
    // void givenValidVideoTextComponent_whenCreateComponent_thenReturnComponent() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "", "", "New Component", module);
    //     Component expectedComponent = new Component(0L, false, "/projectSoftware//component/videotest-video.mp4", "",
    //             "New Component", module);

    //     when(mockVideo.getOriginalFilename()).thenReturn("test-video.mp4");
    //     when(mockVideo.getBytes()).thenReturn("dummy video content".getBytes());
    //     when(mockVideo.isEmpty()).thenReturn(false);

    //     Component response = componentService.createComponent(componentDTO, null, mockVideo);

    //     assertNotNull(response.getVideoPath());
    //     assertEquals(expectedComponent.getText(), response.getText());
    //     assertEquals(expectedComponent.getImagePath(), response.getImagePath());
    //     assertEquals(expectedComponent.getVideoPath(), response.getVideoPath());
    //     assertEquals(expectedComponent.getActive(), response.getActive());
    // }

    // @Test
    // void givenInvalidVideoImageComponent_whenCreateComponent_thenThrowException() throws Exception {
    //     ComponentDTO componentDTO = new ComponentDTO(false, "", "", "", module);

    //     when(mockVideo.getOriginalFilename()).thenReturn("test-video.mp4");
    //     when(mockVideo.getBytes()).thenReturn("dummy video content".getBytes());
    //     when(mockVideo.isEmpty()).thenReturn(false);
    //     when(mockImage.getOriginalFilename()).thenReturn("test-image.jpg");
    //     when(mockImage.getBytes()).thenReturn("dummy image content".getBytes());
    //     when(mockImage.isEmpty()).thenReturn(false);

    //     IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
    //             () -> componentService.createComponent(componentDTO, mockImage, mockVideo));

    //     assertEquals("Module video and image cannot both be filled in at the same time", exception.getMessage());
    // }

    @Test
    void givenModuleId_whenGetComponents_thenReturnComponents() {

        Long moduleId = module.getId();

        List<ComponentShowDTO> components = componentService.getComponentsByModule(moduleId);

        assertNotNull(components);

    }

}

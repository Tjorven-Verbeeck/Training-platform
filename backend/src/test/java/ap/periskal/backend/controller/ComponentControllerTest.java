package ap.periskal.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import ap.periskal.backend.service.ComponentService;
import ap.periskal.backend.service.ModuleService;

public class ComponentControllerTest {

    private ComponentController componentController;
    private ComponentService componentService;

    @BeforeEach
    public void setUp() {
        componentService = Mockito.mock(ComponentService.class);
        componentController = new ComponentController(componentService);
    }

    // @Test
    // void givenValidFile_whenUploadVideo_thenReturnStatusCreatedAndFileList()
    // throws Exception {
    // MockMultipartFile file = new MockMultipartFile("video", "test.mp4",
    // "video/mp4",
    // "sample video content".getBytes());
    // String uploadedFile = "test.mp4";

    // when(componentService.uploadVideo(file)).thenReturn(uploadedFile);

    // ResponseEntity<String> response = componentController.uploadVideo(file);

    // assertEquals(HttpStatus.OK, response.getStatusCode());
    // assertEquals(uploadedFile, response.getBody());
    // verify(componentService, times(1)).uploadVideo(file);
    // }

    // @Test
    // void givenInvalidFile_whenUploadVideo_thenReturnStatusInternalServerError()
    // throws Exception {
    // MockMultipartFile file = new MockMultipartFile("video", "test.mp4",
    // "video/mp4",
    // "sample video content".getBytes());

    // doThrow(new IOException("Upload
    // failed")).when(componentService).uploadVideo(file);

    // ResponseEntity<String> response = componentController.uploadVideo(file);
    // assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    // assertEquals("Upload failed: Upload failed", response.getBody());
    // verify(componentService, times(1)).uploadVideo(file);
    // }
}

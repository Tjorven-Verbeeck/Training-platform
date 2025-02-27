package ap.periskal.backend.controller;

import ap.periskal.backend.service.ModuleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class VideoControllerTest {

    private ModuleController moduleController;
    private ModuleService moduleService;

    @BeforeEach
    public void setUp() {
        moduleService = Mockito.mock(ModuleService.class);
        moduleController = new ModuleController(moduleService);
    }

    @Test
    void givenValidFile_whenUploadVideo_thenReturnStatusCreatedAndFileList() throws Exception {
        MockMultipartFile file = new MockMultipartFile("video", "test.mp4", "video/mp4",
                "sample video content".getBytes());
        String uploadedFile = "test.mp4";

        when(moduleService.uploadVideo(file)).thenReturn(uploadedFile);

        ResponseEntity<String> response = moduleController.uploadVideo(file);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(uploadedFile, response.getBody());
        verify(moduleService, times(1)).uploadVideo(file);
    }

    @Test
    void givenInvalidFile_whenUploadVideo_thenReturnStatusInternalServerError() throws Exception {
        MockMultipartFile file = new MockMultipartFile("video", "test.mp4", "video/mp4",
                "sample video content".getBytes());

        doThrow(new IOException("Upload failed")).when(moduleService).uploadVideo(file);

        ResponseEntity<String> response = moduleController.uploadVideo(file);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Upload failed: Upload failed", response.getBody());
        verify(moduleService, times(1)).uploadVideo(file);
    }
}

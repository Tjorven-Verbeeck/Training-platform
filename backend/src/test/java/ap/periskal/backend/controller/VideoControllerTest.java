package ap.periskal.backend.controller;

import ap.periskal.backend.service.ModuleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class VideoControllerTest {

    private VideoController videoController;
    private ModuleService videoService;

    @BeforeEach
    public void setUp() {
        videoService = Mockito.mock(ModuleService.class);
        videoController = new VideoController(videoService);
    }

    @Test
    void givenValidFile_whenUploadVideo_thenReturnStatusCreatedAndFileList() throws Exception {
        MockMultipartFile file = new MockMultipartFile("video", "test.mp4", "video/mp4",
                "sample video content".getBytes());
        List<MultipartFile> fileList = Collections.singletonList(file);
        List<String> uploadedFiles = Collections.singletonList("test.mp4");

        when(videoService.uploadVideos(fileList)).thenReturn(uploadedFiles);

        ResponseEntity<List<String>> response = videoController.uploadVideos(fileList);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(uploadedFiles, response.getBody());
        verify(videoService, times(1)).uploadVideos(fileList);
    }

    @Test
    void givenInvalidFile_whenUploadVideo_thenReturnStatusInternalServerError() throws Exception {
        MockMultipartFile file = new MockMultipartFile("video", "test.mp4", "video/mp4",
                "sample video content".getBytes());
        List<MultipartFile> fileList = Collections.singletonList(file);

        doThrow(new IOException("Upload failed")).when(videoService).uploadVideos(fileList);

        ResponseEntity<List<String>> response = videoController.uploadVideos(fileList);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(Collections.singletonList("Upload failed: Upload failed"), response.getBody());
        verify(videoService, times(1)).uploadVideos(fileList);
    }
}

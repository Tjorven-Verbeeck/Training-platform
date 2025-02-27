package ap.periskal.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class VideoServiceTest {

    private ModuleService videoService;
    private Path uploadPath;

    @BeforeEach
    void setUp() throws IOException {
        videoService = new ModuleService();
        uploadPath = Paths.get(System.getProperty("user.home") + "/uploads/");

        Files.createDirectories(uploadPath);
    }

    @Test
    void givenValidFiles_whenUploadVideos_thenReturnFileNames() throws IOException {
        MockMultipartFile file = new MockMultipartFile("video", "test.mp4", "video/mp4", "sample content".getBytes());

        List<String> uploadedFiles = videoService.uploadVideos(List.of(file));

        assertFalse(uploadedFiles.isEmpty());
        assertEquals(1, uploadedFiles.size());
        assertEquals("test.mp4", uploadedFiles.get(0));

        Path expectedFilePath = uploadPath.resolve("test.mp4");
        assertTrue(Files.exists(expectedFilePath));

        Files.deleteIfExists(expectedFilePath);
    }

    @Test
    void givenEmptyFile_whenUploadVideos_thenThrowIOException() {
        MockMultipartFile emptyFile = new MockMultipartFile("video", "empty.mp4", "video/mp4", new byte[0]);

        IOException exception = assertThrows(IOException.class, () -> videoService.uploadVideos(List.of(emptyFile)));
        assertEquals("File empty.mp4 is empty", exception.getMessage());
    }
}

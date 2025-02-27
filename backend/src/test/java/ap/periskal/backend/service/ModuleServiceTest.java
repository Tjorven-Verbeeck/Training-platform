package ap.periskal.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

public class ModuleServiceTest {

    private ModuleService moduleService;
    private Path uploadPath;

    @BeforeEach
    void setUp() throws IOException {
        moduleService = new ModuleService();
        uploadPath = Paths.get(System.getProperty("user.home") + "/uploads/");

        Files.createDirectories(uploadPath);
    }

    @Test
    void givenValidFile_whenUploadVideo_thenReturnFileName() throws IOException {
        MockMultipartFile file = new MockMultipartFile("video", "test.mp4", "video/mp4", "sample content".getBytes());

        String uploadedFile = moduleService.uploadVideo(file);

        assertFalse(uploadedFile.isEmpty());
        assertEquals("test.mp4", uploadedFile);

        Path expectedFilePath = uploadPath.resolve("test.mp4");
        assertTrue(Files.exists(expectedFilePath));

        Files.deleteIfExists(expectedFilePath);
    }

    @Test
    void givenEmptyFile_whenUploadVideo_thenThrowIOException() {
        MockMultipartFile emptyFile = new MockMultipartFile("video", "empty.mp4", "video/mp4", new byte[0]);

        IOException exception = assertThrows(IOException.class, () -> moduleService.uploadVideo(emptyFile));
        assertEquals("File is empty", exception.getMessage());
    }
}

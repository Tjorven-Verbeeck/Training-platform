package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

public class ComponentServiceTest {
    private ComponentService componentService;
    private Path uploadPath;

    @BeforeEach
    void setUp() throws IOException {
        uploadPath = Paths.get(System.getProperty("user.home") + "/uploads/");

        Files.createDirectories(uploadPath);
    }

    // @Test
    // void givenValidFile_whenUploadVideo_thenReturnFileName() throws IOException {
    // MockMultipartFile file = new MockMultipartFile("video", "test.mp4",
    // "video/mp4", "sample content".getBytes());

    // String uploadedFile = componentService.uploadVideo(file);

    // assertFalse(uploadedFile.isEmpty());
    // assertEquals("test.mp4", uploadedFile);

    // Path expectedFilePath = uploadPath.resolve("test.mp4");
    // assertTrue(Files.exists(expectedFilePath));

    // Files.deleteIfExists(expectedFilePath);
    // }

    // @Test
    // void givenEmptyFile_whenUploadVideo_thenThrowIOException() {
    // MockMultipartFile emptyFile = new MockMultipartFile("video", "empty.mp4",
    // "video/mp4", new byte[0]);

    // IOException exception = assertThrows(IOException.class, () ->
    // componentService.uploadVideo(emptyFile));
    // assertEquals("File is empty", exception.getMessage());
    // }
}

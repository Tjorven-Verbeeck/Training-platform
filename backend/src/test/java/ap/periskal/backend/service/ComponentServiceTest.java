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

}

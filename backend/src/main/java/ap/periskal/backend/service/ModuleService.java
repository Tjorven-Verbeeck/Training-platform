package ap.periskal.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

@Service
public class ModuleService {

    private static final String UPLOAD_DIR = System.getProperty("user.home") + "/uploads/";

    public String uploadVideo(MultipartFile videoFile) throws IOException {

        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        if (videoFile.isEmpty()) {
            throw new IOException("File is empty");
        }

        String fileName = videoFile.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName).normalize();

        Files.copy(videoFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }
}

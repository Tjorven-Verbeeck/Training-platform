package ap.periskal.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.repository.ModuleRepository;

import java.io.IOException;
import java.nio.file.*;

@Service
public class ModuleService {

    private ModuleRepository moduleRepository;

    private static final String UPLOAD_DIR_VIDEO = System.getProperty("user.home") + "/module/videos";
    private static final String UPLOAD_DIR_IMAGE = System.getProperty("user.home") + "/module/images";

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    public void createModule() {

    }

    public String uploadVideo(MultipartFile videoFile) throws IOException {

        Path uploadPath = Paths.get(UPLOAD_DIR_VIDEO);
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

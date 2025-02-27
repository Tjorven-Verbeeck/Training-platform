package ap.periskal.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class ModuleService {

    private static final String UPLOAD_DIR = System.getProperty("user.home") + "/uploads/";

    public List<String> uploadVideos(List<MultipartFile> videoFiles) throws IOException {
        List<String> uploadedFileNames = new ArrayList<>();

        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        for (MultipartFile file : videoFiles) {
            if (file.isEmpty()) {
                throw new IOException("File " + file.getOriginalFilename() + " is empty");
            }

            String fileName = file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName).normalize();

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            uploadedFileNames.add(fileName);
        }

        return uploadedFileNames;
    }
}

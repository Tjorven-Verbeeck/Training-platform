package ap.periskal.backend.service;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.repository.ComponentRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComponentService {

    private final ComponentRepository componentRepository;

    @Value("${upload.dir}/component/video")
    private String uploadDirVideo;
    @Value("${upload.dir}/component/image")
    private String uploadDirImage;

    public Component createComponent(ComponentDTO componentDTO, MultipartFile imageFile, MultipartFile videoFile)
            throws Exception {

        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = GlobalService.createImage(imageFile, uploadDirImage);
            componentDTO.setImagePath(imagePath);
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            String videoPath = GlobalService.createVideo(videoFile, uploadDirVideo);
            componentDTO.setVideoPath(videoPath);
        }

        if (componentDTO.getModule() == null) {
            throw new Exception("Module cannot be null");
        }

        Component component = Component.builder()
                .imagePath(componentDTO.getImagePath())
                .videoPath(componentDTO.getVideoPath())
                .text(componentDTO.getText())
                .module(componentDTO.getModule())
                .build();

        return componentRepository.save(component);
    }

    public String uploadImage(MultipartFile imageFile) throws Exception {

        Path uploadPath = Paths.get(uploadDirImage);

        return uploadFile(imageFile, uploadPath);
    }

    public String uploadVideo(MultipartFile videoFile) throws Exception {

        Path uploadPath = Paths.get(uploadDirVideo);

        return uploadFile(videoFile, uploadPath);
    }

    private String uploadFile(MultipartFile file, Path uploadPath) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IOException("File is empty");
        }
        Files.createDirectories(uploadPath);

        String fileName = file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName).normalize();

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return filePath.toString();
    }

    public List<Component> getAllComponent() {
        return componentRepository.findAll();
    }
}

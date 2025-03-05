package ap.periskal.backend.service;

import java.io.IOException;
import java.nio.file.*;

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
            String videoPath = GlobalService.createImage(imageFile, uploadDirVideo);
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

    public String uploadVideo(MultipartFile videoFile) throws IOException {
        if (videoFile == null || videoFile.isEmpty()) {
            throw new IOException("Video file is empty");
        }

        Path uploadPath = Paths.get(uploadDirVideo);
        Files.createDirectories(uploadPath);

        String fileName = videoFile.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName).normalize();

        Files.copy(videoFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return filePath.toString();
    }

    public String uploadImage(MultipartFile image) throws Exception {
        if (image == null || image.isEmpty()) {
            throw new IOException("Image file is empty");
        }

        return GlobalService.createImage(image, uploadDirImage);
    }
}

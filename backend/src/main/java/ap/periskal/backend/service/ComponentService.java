package ap.periskal.backend.service;

import java.io.IOException;
import java.nio.file.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

    public Component createComponent(String text, MultipartFile image, MultipartFile video) throws Exception {
        Component.ComponentBuilder builder = Component.builder();

        if (text != null && !text.isBlank()) {
            builder.text(text);
        }
        if (image != null && !image.isEmpty()) {
            if (video != null && !video.isEmpty()) {
                throw new Exception("You cannot have a video and image in the same component.");
            }
            builder.imagePath(uploadImage(image));
        }
        if (video != null && !video.isEmpty()) {
            builder.videoPath(uploadVideo(video));
        }

        Component component = builder.build();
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

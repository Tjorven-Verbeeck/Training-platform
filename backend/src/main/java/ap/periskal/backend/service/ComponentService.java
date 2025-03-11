package ap.periskal.backend.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.repository.ComponentRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComponentService {
    private final ComponentRepository componentRepository;

    @Value("${upload.dir}/component/video") // de "/" voor component kan fout zijn om images op te halen.
    private String uploadDirVideo;
    @Value("${upload.dir}/component/image")
    private String uploadDirImage;

    public Component createComponent(ComponentDTO componentDTO, MultipartFile imageFile, MultipartFile videoFile)
            throws Exception {
        if (imageFile != null && videoFile != null) {
            throw new IllegalArgumentException("Module video and image cannot both be filled in at the same time");
        }
        if (componentDTO.getModule() == null) {
            throw new IllegalArgumentException("Component must be associated with a module");
        }

        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = GlobalService.createImage(imageFile, uploadDirImage);
            componentDTO.setImagePath(imagePath);
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            String videoPath = GlobalService.createVideo(videoFile, uploadDirVideo);
            componentDTO.setVideoPath(videoPath);
        }

        Component component = Component.builder()
                .imagePath(componentDTO.getImagePath())
                .videoPath(componentDTO.getVideoPath())
                .text(componentDTO.getText())
                .module(componentDTO.getModule())
                .build();
        return component;
    }

    public List<ComponentShowDTO> getComponentsByModule(Long moduleId) {
        return componentRepository.findByModuleId(moduleId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ComponentShowDTO convertToDTO(Component component) {
        String base64Media = null;
        String mediaType = null;

        String mediaPath = component.getImagePath() != null ? component.getImagePath() : component.getVideoPath();
        if (mediaPath != null) {
            try {
                Path filePath = Paths.get(mediaPath).normalize();
                byte[] mediaBytes = Files.readAllBytes(filePath);
                base64Media = Base64.getEncoder().encodeToString(mediaBytes);

                if (mediaPath.endsWith(".mp4")) {
                    mediaType = "video/mp4";
                    base64Media = "data:video/mp4;base64," + base64Media;
                } else {
                    mediaType = "image/jpeg";
                    base64Media = "data:image/jpeg;base64," + base64Media;
                }
            } catch (Exception e) {
                base64Media = null;
                mediaType = null;
            }
        }

        return new ComponentShowDTO(
                component.getId(),
                component.getText(),
                mediaType,
                base64Media);
    }

}

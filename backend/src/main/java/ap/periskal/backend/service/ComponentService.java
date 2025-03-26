package ap.periskal.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ComponentService {

    private final ComponentRepository componentRepository;
    private final ModuleRepository moduleRepository;

    public ComponentService(ComponentRepository componentRepository, ModuleRepository moduleRepository) {
        this.componentRepository = componentRepository;
        this.moduleRepository = moduleRepository;
    }

    @Value("${upload.dir}/component/video")
    private String uploadDirVideo;

    @Value("${upload.dir}/component/image")
    private String uploadDirImage;

    public Component updateComponent(ComponentDTO componentDTO) {
        Component component = componentRepository.findById(componentDTO.getId())
                .orElseThrow(() -> {
                    String message = "Component not found with ID: " + componentDTO.getId();
                    log.error(message);
                    throw new EntityNotFoundException(message);
                });

        component.setText(componentDTO.getText());
        component.setActive(componentDTO.isActive());
        component.setImagePath(componentDTO.getImagePath());
        component.setVideoPath(componentDTO.getVideoPath());

        return componentRepository.save(component);
    }

    public Component createComponent(ComponentDTO componentDTO) {
        Module module = moduleRepository.findById(componentDTO.getModuleId())
                .orElseThrow(() -> {
                    String message = "Module not found with ID: " + componentDTO.getModuleId();
                    log.error(message);
                    throw new EntityNotFoundException(message);
                });

        Component component = new Component();
        component.setText(componentDTO.getText());
        component.setActive(componentDTO.isActive());
        component.setImagePath(componentDTO.getImagePath());
        component.setVideoPath(componentDTO.getVideoPath());
        component.setModule(module);

        return componentRepository.save(component);
    }

    public List<ComponentShowDTO> getComponentsByModule(Long moduleId) {
        List<ComponentShowDTO> components = componentRepository.findByModuleId(moduleId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        if (components.isEmpty()) {
            String message = "No components found for module ID: " + moduleId;
            log.error(message);
            throw new EntityNotFoundException(message);
        }

        return components;
    }

    public ComponentShowDTO getComponent(Long id) {
        Component component = componentRepository.findById(id)
                .orElseThrow(() -> {
                    String message = "Component not found with ID: " + id;
                    log.error(message);
                    throw new EntityNotFoundException(message);
                });
        return convertToDTO(component);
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
            } catch (IOException e) {
                log.error("Error converting media at {}: {}", mediaPath, e.getMessage());
                base64Media = null;
                mediaType = null;
            }
        }

        return ComponentShowDTO.builder()
                .id(component.getId())
                .text(component.getText())
                .active(component.getActive())
                .moduleId(component.getModule().getId())
                .mediaType(mediaType)
                .base64Media(base64Media)
                .build();
    }

    public void applyMediaPaths(ComponentDTO componentDTO, MultipartFile imageFile, MultipartFile videoFile)
            throws IOException {
        Map<String, String> mediaPaths = GlobalService.saveMedia(imageFile, videoFile, uploadDirImage, uploadDirVideo);
        if (mediaPaths.containsKey("imagePath")) {
            componentDTO.setImagePath(mediaPaths.get("imagePath"));
        }
        if (mediaPaths.containsKey("videoPath")) {
            componentDTO.setVideoPath(mediaPaths.get("videoPath"));
        }
    }
}

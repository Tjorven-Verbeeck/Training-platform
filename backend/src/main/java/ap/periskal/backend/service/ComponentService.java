package ap.periskal.backend.service;

import java.io.IOException;
import java.lang.reflect.Method;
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

        component.setTextEnglish(componentDTO.getTextEnglish());
        component.setActive(componentDTO.isActive());
        component.setImagePathEnglish(componentDTO.getImagePathEnglish());
        component.setVideoPathEnglish(componentDTO.getVideoPathEnglish());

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
        component.setTextEnglish(componentDTO.getTextEnglish());
        component.setActive(componentDTO.isActive());
        component.setImagePathEnglish(componentDTO.getImagePathEnglish());
        component.setVideoPathEnglish(componentDTO.getVideoPathEnglish());
        component.setTextDutch(componentDTO.getTextDutch());
        component.setImagePathDutch(componentDTO.getImagePathDutch());
        component.setVideoPathDutch(componentDTO.getVideoPathDutch());
        component.setTextGerman(componentDTO.getTextGerman());
        component.setImagePathGerman(componentDTO.getImagePathGerman());
        component.setVideoPathGerman(componentDTO.getVideoPathGerman());
        component.setTextFrench(componentDTO.getTextFrench());
        component.setImagePathFrench(componentDTO.getImagePathFrench());
        component.setVideoPathFrench(componentDTO.getVideoPathFrench());
        component.setModule(module);

        return componentRepository.save(component);
    }

    public List<ComponentShowDTO> getComponentsByModule(Long moduleId, String language) {
        List<ComponentShowDTO> components = componentRepository.findByModuleId(moduleId)
                .stream()
                .map(component -> convertToDTO(component, language))
                .collect(Collectors.toList());

        if (components.isEmpty()) {
            String message = "No components found for module ID: " + moduleId;
            log.error(message);
            throw new EntityNotFoundException(message);
        }

        return components;
    }

    public ComponentShowDTO getComponent(Long id, String lang) {
        Component component = componentRepository.findById(id)
                .orElseThrow(() -> {
                    String message = "Component not found with ID: " + id;
                    log.error(message);
                    throw new EntityNotFoundException(message);
                });
        return convertToDTO(component, lang);
    }

    private ComponentShowDTO convertToDTO(Component component, String lang) {
        String base64Media = null;
        String mediaType = null;
        String text = null;
        String mediaPath = null;
        String language = "English";

        if (lang == "en") {
            language = "English";
        } else if (lang == "de") {
            language = "German";
        } else if (lang == "nl") {
            language = "Dutch";
        } else if (lang == "fr") {
            language = "French";
        }

        try {

            String textMethodName = "getText" + language;
            Method textMethod = Component.class.getMethod(textMethodName);
            text = (String) textMethod.invoke(component);
        } catch (Exception e) {
            text = component.getTextEnglish();
        }

        try {

            String imageMethodName = "getImagePath" + language;
            Method imageMethod = Component.class.getMethod(imageMethodName);
            mediaPath = (String) imageMethod.invoke(component);
        } catch (Exception e) {
            mediaPath = null;
        }

        try {
            if (mediaPath == null) {
                String videoMethodName = "getVideoPath" + language;
                Method videoMethod = Component.class.getMethod(videoMethodName);
                mediaPath = (String) videoMethod.invoke(component);
            }
        } catch (Exception e) {
            mediaPath = null;
        }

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
                .text(text)
                .active(component.getActive())
                .moduleId(component.getModule().getId())
                .mediaType(mediaType)
                .base64Media(base64Media)
                .build();
    }

    public void applyMediaPaths(ComponentDTO componentDTO, MultipartFile imageFile, MultipartFile videoFile, String language)
            throws IOException {
        Map<String, String> mediaPaths = GlobalService.saveMedia(imageFile, videoFile, uploadDirImage, uploadDirVideo, language);
        if (mediaPaths.containsKey("imagePath")) {
            componentDTO.setImagePathEnglish(mediaPaths.get("imagePath"));
        }
        if (mediaPaths.containsKey("videoPath")) {
            componentDTO.setVideoPathEnglish(mediaPaths.get("videoPath"));
        }
    }
}

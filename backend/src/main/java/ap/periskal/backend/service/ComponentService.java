package ap.periskal.backend.service;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;

@Service
public class ComponentService {

    private ComponentRepository componentRepository;
    private final ModuleRepository moduleRepository;

    public ComponentService(ComponentRepository componentRepository, ModuleRepository moduleRepository) {
        this.componentRepository = componentRepository;
        this.moduleRepository = moduleRepository;
    }

    @Value("${upload.dir}/component/video")
    private String uploadDirVideo;
    @Value("${upload.dir}/component/image")
    private String uploadDirImage;

    public Component updateComponent(ComponentDTO componentDTO) throws Exception {

        Component component;
        component = componentRepository.findById(componentDTO.getId())
                .orElseThrow(() -> new Exception("Component not found with ID:" + componentDTO.getId()));

        component.setTextEnglish(componentDTO.getTextEnglish());
        component.setActive(componentDTO.isActive());
        component.setImagePathEnglish(componentDTO.getImagePathEnglish());
        component.setVideoPathEnglish(componentDTO.getVideoPathEnglish());

        return componentRepository.save(component);
    }

    public Component createComponent(ComponentDTO componentDTO) throws Exception {
        Module module = moduleRepository.findById(componentDTO.getModuleId())
                .orElseThrow(() -> new Exception("Module not found with ID: " + componentDTO.getModuleId()));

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
        System.out.println("yoehoe " + component);

        return componentRepository.save(component);
    }

    public List<ComponentShowDTO> getComponentsByModule(Long moduleId, String language) {
        return componentRepository.findByModuleId(moduleId)
                .stream()
                .map(component -> convertToDTO(component, language))
                .collect(Collectors.toList());
    }

    public ComponentShowDTO getComponent(Long id, String lang) throws Exception {
        Optional<Component> component = componentRepository.findById(id);
        if (component.isPresent()) {
            return convertToDTO(component.get(), lang);
        } else {
            throw new Exception("Component not found with ID: " + id);
        }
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
            } catch (Exception e) {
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

}

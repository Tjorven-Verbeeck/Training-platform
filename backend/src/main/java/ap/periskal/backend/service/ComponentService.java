package ap.periskal.backend.service;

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

        component.setText(componentDTO.getText());
        component.setActive(componentDTO.isActive());
        component.setImagePath(componentDTO.getImagePath());
        component.setVideoPath(componentDTO.getVideoPath());

        return componentRepository.save(component);
    }

    public Component createComponent(ComponentDTO componentDTO) throws Exception {
        Module module = moduleRepository.findById(componentDTO.getModuleId())
                .orElseThrow(() -> new Exception("Module not found with ID: " + componentDTO.getModuleId()));

        Component component = new Component();
        component.setText(componentDTO.getText());
        component.setActive(componentDTO.isActive());
        component.setImagePath(componentDTO.getImagePath());
        component.setVideoPath(componentDTO.getVideoPath());
        component.setModule(module);

        return componentRepository.save(component);
    }

    public List<ComponentShowDTO> getComponentsByModule(Long moduleId) {
        return componentRepository.findByModuleId(moduleId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ComponentShowDTO getComponent(Long id) throws Exception {
        Optional<Component> component = componentRepository.findById(id);
        if (component.isPresent()) {
            return convertToDTO(component.get());
        } else {
            throw new Exception("Component not found with ID: " + id);
        }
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

        return ComponentShowDTO.builder()
            .id(component.getId())
            .text(component.getText())
            .active(component.getActive())
            .moduleId(component.getModule().getId())
            .mediaType(mediaType)
            .base64Media(base64Media)
            .build();
    }

}

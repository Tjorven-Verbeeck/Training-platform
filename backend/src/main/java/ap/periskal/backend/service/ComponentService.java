package ap.periskal.backend.service;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowAdminDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.dto.EditComponentDTO;
import ap.periskal.backend.exception.io.FileReadException;
import ap.periskal.backend.exception.notfound.ComponentNotFoundException;
import ap.periskal.backend.exception.notfound.ModuleNotFoundException;
import ap.periskal.backend.exception.validation.UnsupportedLanguageException;
import ap.periskal.backend.exception.validation.media.InvalidFileTypeException;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;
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

    public ComponentDTO updateComponent(ComponentDTO componentDTO) {
        Component component = componentRepository.findById(componentDTO.getId())
                .orElseThrow(() -> {
                    String message = "Component not found with ID: " + componentDTO.getId();
                    log.error(message);
                    return new ComponentNotFoundException(message);
                });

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

        Component updatedComponent = componentRepository.save(component);
        return convertToDTO(updatedComponent);
    }

    public ComponentDTO createComponent(ComponentDTO componentDTO) {
        Module module = moduleRepository.findById(componentDTO.getModuleId())
                .orElseThrow(() -> {
                    String message = "Module not found with ID: " + componentDTO.getModuleId();
                    log.error(message);
                    return new ModuleNotFoundException(message);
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

        Component savedComponent = componentRepository.save(component);
        return convertToDTO(savedComponent);

    }

    public List<ComponentShowAdminDTO> getComponentsByModule(Long moduleId) {
        List<ComponentShowAdminDTO> components = componentRepository.findByModuleId(moduleId)
                .stream()
                .map(component -> convertToAdminDTO(component))
                .collect(Collectors.toList());

        if (components.isEmpty()) {
            String message = "No components found for module ID: " + moduleId;
            log.error(message);
            throw new ComponentNotFoundException(message);
        }
        return components;
    }

    public List<ComponentShowDTO> getActiveComponentsByModule(Long moduleId, String language) {
        List<ComponentShowDTO> components = componentRepository.findByModuleIdAndActiveTrue(moduleId)
                .stream()
                .map(component -> convertToShowDTO(component, language))
                .collect(Collectors.toList());

        if (components.isEmpty()) {
            String message = "No components found for module ID: " + moduleId;
            log.error(message);
            throw new ComponentNotFoundException(message);
        }
        return components;
    }

    public EditComponentDTO getComponent(Long id) {
        Component component = componentRepository.findById(id)
                .orElseThrow(() -> {
                    String message = "Component not found with ID: " + id;
                    log.error(message);
                    return new ComponentNotFoundException(message);
                });
        return convertToEditDTO(component);
    }

    EditComponentDTO convertToEditDTO(Component component) {

        String textEnglish = component.getTextEnglish();
        String textDutch = component.getTextDutch();
        String textGerman = component.getTextGerman();
        String textFrench = component.getTextFrench();

        String[] mediaPathsEnglish = { component.getImagePathEnglish(), component.getVideoPathEnglish() };
        String[] mediaPathsDutch = { component.getImagePathDutch(), component.getVideoPathDutch() };
        String[] mediaPathsGerman = { component.getImagePathGerman(), component.getVideoPathGerman() };
        String[] mediaPathsFrench = { component.getImagePathFrench(), component.getVideoPathFrench() };

        String base64MediaEnglish = null, mediaType = null;
        String base64MediaDutch = null;
        String base64MediaGerman = null;
        String base64MediaFrench = null;

        for (String mediaPath : mediaPathsEnglish) {
            if (mediaPath != null) {
                try {
                    Path filePath = Paths.get(mediaPath).normalize();
                    byte[] mediaBytes = Files.readAllBytes(filePath);
                    String base64Encoded = Base64.getEncoder().encodeToString(mediaBytes);

                    if (GlobalService.isVideoFile(mediaPath)) {
                        mediaType = "video/mp4";
                        base64MediaEnglish = "data:video/mp4;base64," + base64Encoded;
                    } else if (GlobalService.isImageFile(mediaPath)) {
                        mediaType = "image/jpeg";
                        base64MediaEnglish = "data:image/jpeg;base64," + base64Encoded;
                    }
                    break;
                } catch (IOException e) {
                    log.error("Error reading media file at {}: {}", mediaPath, e.getMessage());
                }
            }
        }

        for (String mediaPath : mediaPathsDutch) {
            if (mediaPath != null) {
                try {
                    Path filePath = Paths.get(mediaPath).normalize();
                    byte[] mediaBytes = Files.readAllBytes(filePath);
                    String base64Encoded = Base64.getEncoder().encodeToString(mediaBytes);
                    base64MediaDutch = GlobalService.isVideoFile(mediaPath)
                            ? "data:video/mp4;base64," + base64Encoded
                            : "data:image/jpeg;base64," + base64Encoded;
                    break;
                } catch (IOException e) {
                    log.error("Error reading media file at {}: {}", mediaPath, e.getMessage());
                }
            }
        }

        for (String mediaPath : mediaPathsGerman) {
            if (mediaPath != null) {
                try {
                    Path filePath = Paths.get(mediaPath).normalize();
                    byte[] mediaBytes = Files.readAllBytes(filePath);
                    String base64Encoded = Base64.getEncoder().encodeToString(mediaBytes);
                    base64MediaGerman = GlobalService.isVideoFile(mediaPath)
                            ? "data:video/mp4;base64," + base64Encoded
                            : "data:image/jpeg;base64," + base64Encoded;
                    break;
                } catch (IOException e) {
                    log.error("Error reading media file at {}: {}", mediaPath, e.getMessage());
                }
            }
        }

        for (String mediaPath : mediaPathsFrench) {
            if (mediaPath != null) {
                try {
                    Path filePath = Paths.get(mediaPath).normalize();
                    byte[] mediaBytes = Files.readAllBytes(filePath);
                    String base64Encoded = Base64.getEncoder().encodeToString(mediaBytes);
                    base64MediaFrench = GlobalService.isVideoFile(mediaPath)
                            ? "data:video/mp4;base64," + base64Encoded
                            : "data:image/jpeg;base64," + base64Encoded;
                    break;
                } catch (IOException e) {
                    log.error("Error reading media file at {}: {}", mediaPath, e.getMessage());
                }
            }
        }

        return EditComponentDTO.builder()
                .id(component.getId())
                .textEnglish(textEnglish)
                .base64MediaEnglish(base64MediaEnglish)
                .imagePathEnglish(mediaPathsEnglish[0])
                .videoPathEnglish(mediaPathsEnglish[1])
                .textDutch(textDutch)
                .base64MediaDutch(base64MediaDutch)
                .imagePathDutch(mediaPathsDutch[0])
                .videoPathDutch(mediaPathsDutch[1])
                .textGerman(textGerman)
                .base64MediaGerman(base64MediaGerman)
                .imagePathGerman(mediaPathsGerman[0])
                .videoPathGerman(mediaPathsGerman[1])
                .textFrench(textFrench)
                .base64MediaFrench(base64MediaFrench)
                .imagePathFrench(mediaPathsFrench[0])
                .videoPathFrench(mediaPathsFrench[1])
                .mediaType(mediaType)
                .active(component.getActive())
                .moduleId(component.getModule().getId())
                .build();
    }

    ComponentShowAdminDTO convertToAdminDTO(Component component) {

        String textEnglish = component.getTextEnglish();
        String textDutch = component.getTextDutch();
        String textGerman = component.getTextGerman();
        String textFrench = component.getTextFrench();

        String base64MediaEnglish = null, mediaType = null;
        String base64MediaDutch = null;
        String base64MediaGerman = null;
        String base64MediaFrench = null;

        return ComponentShowAdminDTO.builder()
                .id(component.getId())
                .textEnglish(textEnglish)
                .base64MediaEnglish(base64MediaEnglish)
                .textDutch(textDutch)
                .base64MediaDutch(base64MediaDutch)
                .textGerman(textGerman)
                .base64MediaGerman(base64MediaGerman)
                .textFrench(textFrench)
                .base64MediaFrench(base64MediaFrench)
                .mediaType(mediaType)
                .active(component.getActive())
                .moduleId(component.getModule().getId())
                .build();
    }

    private ComponentDTO convertToDTO(Component component) {
        return ComponentDTO.builder()
                .id(component.getId())
                .textEnglish(component.getTextEnglish())
                .textDutch(component.getTextDutch())
                .textGerman(component.getTextGerman())
                .textFrench(component.getTextFrench())
                .active(component.getActive())
                .imagePathEnglish(component.getImagePathEnglish())
                .imagePathDutch(component.getImagePathDutch())
                .imagePathGerman(component.getImagePathGerman())
                .imagePathFrench(component.getImagePathFrench())
                .videoPathEnglish(component.getVideoPathEnglish())
                .videoPathDutch(component.getVideoPathDutch())
                .videoPathGerman(component.getVideoPathGerman())
                .videoPathFrench(component.getVideoPathFrench())
                .moduleId(component.getModule().getId())
                .build();
    }

    private ComponentShowDTO convertToShowDTO(Component component, String lang) {
        String language = getLanguage(lang);

        String text = getComponentField(component, "getText" + language, null);
        if (text == null || text.trim().isEmpty()) {
            text = component.getTextEnglish();
        }

        String mediaPath = getComponentField(component, "getImagePath" + language, null);
        if (mediaPath == null) {
            mediaPath = getComponentField(component, "getVideoPath" + language, null);
        }

        if (mediaPath == null) {
            mediaPath = component.getImagePathEnglish();
            if (mediaPath == null) {
                mediaPath = component.getVideoPathEnglish();
            }
        }

        String base64Media = null;
        String mediaType = null;

        if (mediaPath != null) {
            try {
                Path filePath = Paths.get(mediaPath).normalize();
                byte[] mediaBytes = Files.readAllBytes(filePath);
                base64Media = Base64.getEncoder().encodeToString(mediaBytes);

                if (GlobalService.isVideoFile(mediaPath)) {
                    mediaType = "video/mp4";
                    base64Media = "data:video/mp4;base64," + base64Media;
                } else if (GlobalService.isImageFile(mediaPath)) {
                    mediaType = "image/jpeg";
                    base64Media = "data:image/jpeg;base64," + base64Media;
                } else {
                    String message = "Unsupported media format for file: " + mediaPath;
                    log.error(message);
                    throw new InvalidFileTypeException(message);
                }
            } catch (IOException e) {
                log.error("Error reading media file at {}: {}", mediaPath, e.getMessage());
                throw new FileReadException("Error reading media file: " + mediaPath);
            }
        }

        return ComponentShowDTO.builder()
                .id(component.getId())
                .text(text)
                .active(component.getActive())
                .moduleId(component.getModule().getId())
                .base64Media(base64Media)
                .mediaType(mediaType)
                .build();
    }

    private String getLanguage(String lang) {
        System.out.println("test");
        switch (lang) {
            case "de":
                return "German";
            case "nl":
                return "Dutch";
            case "fr":
                return "French";
            case "en":
                return "English";
            default:
                String message = "Unsupported language: " + lang;
                log.error(message);
                throw new UnsupportedLanguageException(message);
        }
    }

    private String getComponentField(Component component, String methodName, String defaultValue) {
        try {
            Method method = Component.class.getMethod(methodName);
            return (String) method.invoke(component);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public Map<String, String> saveComponentMedia(
            MultipartFile imageFileEnglish, MultipartFile videoFileEnglish,
            MultipartFile imageFileDutch, MultipartFile videoFileDutch,
            MultipartFile imageFileGerman, MultipartFile videoFileGerman,
            MultipartFile imageFileFrench, MultipartFile videoFileFrench) {

        Map<String, String> mediaPaths = new HashMap<>();
        mediaPaths.putAll(
                GlobalService.saveMedia(imageFileEnglish, videoFileEnglish, uploadDirImage, uploadDirVideo, "English"));
        mediaPaths.putAll(
                GlobalService.saveMedia(imageFileDutch, videoFileDutch, uploadDirImage, uploadDirVideo, "Dutch"));
        mediaPaths.putAll(
                GlobalService.saveMedia(imageFileGerman, videoFileGerman, uploadDirImage, uploadDirVideo, "German"));
        mediaPaths.putAll(
                GlobalService.saveMedia(imageFileFrench, videoFileFrench, uploadDirImage, uploadDirVideo, "French"));

        return mediaPaths;
    }

    // Negeerd voor refactor, zal binnenkort wegmoeten
    public void applyMediaPaths(ComponentDTO componentDTO, MultipartFile imageFile, MultipartFile videoFile,
            String language) {
        Map<String, String> mediaPaths = GlobalService.saveMedia(imageFile, videoFile, uploadDirImage, uploadDirVideo,
                language);
        if (mediaPaths.containsKey("imagePath")) {
            componentDTO.setImagePathEnglish(mediaPaths.get("imagePath"));
        }
        if (mediaPaths.containsKey("videoPath")) {
            componentDTO.setVideoPathEnglish(mediaPaths.get("videoPath"));
        }
    }
}

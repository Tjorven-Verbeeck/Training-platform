package ap.periskal.backend.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowAdminDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.exception.io.FileReadException;
import ap.periskal.backend.service.ComponentService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/component")
public class ComponentController {
    private final ComponentService componentService;

    @Value("${upload.dir}/component/video")
    String uploadDirVideo;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ComponentDTO> createComponent(
            @RequestPart("component") ComponentDTO componentDTO,
            @RequestParam Map<String, MultipartFile> files) {
        Map<String, MultipartFile> images = new HashMap<>();
        Map<String, MultipartFile> videos = new HashMap<>();

        for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith("componentImages")) {
                String lang = key.substring("componentImages".length());
                images.put(lang, entry.getValue());
            } else if (key.startsWith("videoFile")) {
                String lang = key.substring("videoFile".length());
                videos.put(lang, entry.getValue());
            }
        }

        ComponentDTO createdComponent = componentService.createComponent(componentDTO, images, videos);
        return ResponseEntity.ok(createdComponent);
    }

    @PutMapping(consumes = "multipart/form-data")
    public ResponseEntity<ComponentDTO> updateComponent(
            @RequestPart("component") ComponentDTO componentDTO,
            @RequestParam Map<String, MultipartFile> files) throws Exception {
        Map<String, MultipartFile> images = new HashMap<>();
        Map<String, MultipartFile> videos = new HashMap<>();

        for (Map.Entry<String, MultipartFile> entry : files.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith("componentImages")) {
                String lang = key.substring("componentImages".length());
                images.put(lang, entry.getValue());
            } else if (key.startsWith("videoFile")) {
                String lang = key.substring("videoFile".length());
                videos.put(lang, entry.getValue());
            }
        }

        ComponentDTO updatedComponent = componentService.updateComponent(componentDTO, images,
                videos);
        return ResponseEntity.ok(updatedComponent);
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<List<ComponentShowAdminDTO>> getComponentsByModule(@PathVariable Long id) {

        List<ComponentShowAdminDTO> components = componentService.getComponentsByModule(id);
        return ResponseEntity.ok(components);
    }

    @GetMapping("/active/{id}")
    public ResponseEntity<List<ComponentShowDTO>> getActiveComponentsByModule(@PathVariable Long id,
            @RequestHeader("Accept-Language") String lang, Principal principal) {
        String userId = principal.getName();
        List<ComponentShowDTO> components = componentService.getActiveComponentsByModule(id, userId, lang);
        return ResponseEntity.ok(components);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComponentShowAdminDTO> getComponent(@PathVariable Long id,
            @RequestHeader("Accept-Language") String lang) throws FileReadException {
        ComponentShowAdminDTO component = componentService.getComponent(id);
        return ResponseEntity.ok(component);
    }
}

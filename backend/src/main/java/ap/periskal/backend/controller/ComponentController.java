package ap.periskal.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.service.ComponentService;

@RestController
@RequestMapping("/component")
public class ComponentController {
    private final ComponentService componentService;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Component> createComponent(@RequestPart("component") ComponentDTO componentDTO,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestPart(value = "videoFile", required = false) MultipartFile videoFile) {
        try {
            Component newComponent = componentService.createComponent(componentDTO, imageFile, videoFile);
            return ResponseEntity.ok(newComponent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{moduleId}")
    public ResponseEntity<List<ComponentShowDTO>> getComponentsByModule(@PathVariable Long moduleId) {
        List<ComponentShowDTO> components = componentService.getComponentsByModule(moduleId);
        if (components.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(components);
    }

}

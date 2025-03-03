package ap.periskal.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.model.Component;
import ap.periskal.backend.service.ComponentService;

@RestController
@RequestMapping("/component")
public class ComponentController {
    private final ComponentService componentService;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @PostMapping("/{id}/text")
    public ResponseEntity<Component> createTextComponent(@RequestParam Long moduleId, @RequestParam String text)
            throws Exception {
        return ResponseEntity.ok(componentService.createComponent(moduleId, text, null, null));
    }

    @PostMapping("/{id}/image")
    public ResponseEntity<Component> createImageComponent(@RequestParam Long moduleId,
            @RequestParam MultipartFile image) throws Exception {
        return ResponseEntity.ok(componentService.createComponent(moduleId, null, image, null));
    }

    @PostMapping("/{id}/video")
    public ResponseEntity<Component> createVideoComponent(@RequestParam Long moduleId,
            @RequestParam MultipartFile video) throws Exception {
        return ResponseEntity.ok(componentService.createComponent(moduleId, null, null, video));
    }

    @PostMapping("/{id}/text-video")
    public ResponseEntity<Component> createTextAndVideoComponent(@RequestParam Long moduleId, @RequestParam String text,
            @RequestParam MultipartFile video) throws Exception {
        return ResponseEntity.ok(componentService.createComponent(moduleId, text, null, video));
    }

    @PostMapping("/{id}/text-image")
    public ResponseEntity<Component> createTextAndImageComponent(@RequestParam Long moduleId, @RequestParam String text,
            @RequestParam MultipartFile image) throws Exception {
        return ResponseEntity.ok(componentService.createComponent(moduleId, text, image, null));
    }
}

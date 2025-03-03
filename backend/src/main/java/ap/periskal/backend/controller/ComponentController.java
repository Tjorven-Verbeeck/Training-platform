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

    @PostMapping("/text")
    public ResponseEntity<Component> createTextComponent(@RequestParam String text) throws Exception {
        return ResponseEntity.ok(componentService.createComponent(text, null, null));
    }

    @PostMapping("/image")
    public ResponseEntity<Component> createImageComponent(@RequestParam MultipartFile image) throws Exception {
        return ResponseEntity.ok(componentService.createComponent(null, image, null));
    }

    @PostMapping("/video")
    public ResponseEntity<Component> createVideoComponent(@RequestParam MultipartFile video) throws Exception {
        return ResponseEntity.ok(componentService.createComponent(null, null, video));
    }

    @PostMapping("/text-video")
    public ResponseEntity<Component> createTextAndVideoComponent(@RequestParam String text,
            @RequestParam MultipartFile video) throws Exception {
        return ResponseEntity.ok(componentService.createComponent(text, null, video));
    }

    @PostMapping("/text-image")
    public ResponseEntity<Component> createTextAndImageComponent(@RequestParam String text,
            @RequestParam MultipartFile image) throws Exception {
        return ResponseEntity.ok(componentService.createComponent(text, image, null));
    }
}

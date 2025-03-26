package ap.periskal.backend.controller;

import java.io.IOException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.service.ComponentService;
import ap.periskal.backend.service.GlobalService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/component")
public class ComponentController {

    private final ComponentService componentService;

    @Value("${upload.dir}/component/video")
    private String uploadDirVideo;

    @Value("${upload.dir}/component/image")
    private String uploadDirImage;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> createComponentMedia(
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestPart(value = "videoFile", required = false) MultipartFile videoFile) {
        try {
            Map<String, String> mediaPaths = GlobalService.saveMedia(imageFile, videoFile, uploadDirImage,
                    uploadDirVideo);
            return ResponseEntity.ok(mediaPaths);

        } catch (EntityNotFoundException e) {
            log.error("Module not found: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            log.error("Error saving media: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to save media"));
        }
    }

    @PutMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> updateComponent(
            @RequestPart("component") ComponentDTO componentDTO,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestPart(value = "videoFile", required = false) MultipartFile videoFile) {

        try {
            componentService.applyMediaPaths(componentDTO, imageFile, videoFile);
            Component updatedComponent = componentService.updateComponent(componentDTO);
            return ResponseEntity.ok(updatedComponent);

        } catch (EntityNotFoundException e) {
            log.error("Component not found: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            log.error("IO error while updating component: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to process media files"));
        } catch (Exception e) {
            log.error("Unexpected error updating component: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Unexpected server error"));
        }
    }

    @PostMapping(value = "/create", consumes = "multipart/form-data")
    public ResponseEntity<?> createComponent(
            @RequestPart("component") ComponentDTO componentDTO,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestPart(value = "videoFile", required = false) MultipartFile videoFile) {
        try {
            componentService.applyMediaPaths(componentDTO, imageFile, videoFile);
            Component createdComponent = componentService.createComponent(componentDTO);
            return ResponseEntity.ok(createdComponent);

        } catch (IllegalArgumentException e) {
            log.error("Invalid media data: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            log.error("IO error while creating componentData: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to process media files"));
        } catch (Exception e) {
            log.error("Unexpected error creating componentData: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Unexpected server error"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getComponent(@PathVariable Long id) {
        try {
            ComponentShowDTO component = componentService.getComponent(id);
            return ResponseEntity.ok(component);

        } catch (EntityNotFoundException e) {
            log.error("Component not found with id {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Unexpected error retrieving component: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Unexpected server error"));
        }
    }
}

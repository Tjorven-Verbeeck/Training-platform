package ap.periskal.backend.controller;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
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
    String uploadDirVideo;

    @Value("${upload.dir}/component/image")
    String uploadDirImage;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> createComponentMedia(
            @RequestPart(value = "imageFileEnglish", required = false) MultipartFile imageFileEnglish,
            @RequestPart(value = "videoFileEnglish", required = false) MultipartFile videoFileEnglish,
            @RequestPart(value = "imageFileDutch", required = false) MultipartFile imageFileDutch,
            @RequestPart(value = "videoFileDutch", required = false) MultipartFile videoFileDutch,
            @RequestPart(value = "imageFileGerman", required = false) MultipartFile imageFileGerman,
            @RequestPart(value = "videoFileGerman", required = false) MultipartFile videoFileGerman,
            @RequestPart(value = "imageFileFrench", required = false) MultipartFile imageFileFrench,
            @RequestPart(value = "videoFileFrench", required = false) MultipartFile videoFileFrench) {
        try {
            Map<String, String> mediaPaths = new HashMap<>();
            mediaPaths.putAll(GlobalService.saveMedia(imageFileEnglish, videoFileEnglish, uploadDirImage,
                    uploadDirVideo, "English"));
            mediaPaths.putAll(
                    GlobalService.saveMedia(imageFileDutch, videoFileDutch, uploadDirImage, uploadDirVideo, "Dutch"));
            mediaPaths.putAll(GlobalService.saveMedia(imageFileGerman, videoFileGerman, uploadDirImage, uploadDirVideo,
                    "German"));
            mediaPaths.putAll(GlobalService.saveMedia(imageFileFrench, videoFileFrench, uploadDirImage, uploadDirVideo,
                    "French"));
            System.out.println("test: " + mediaPaths);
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
            componentService.applyMediaPaths(componentDTO, imageFile, videoFile, "English");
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
    public ResponseEntity<Map<String, Object>> createComponent(
            @RequestPart("component") ComponentDTO componentDTO,
            @RequestPart(value = "imageFileEnglish", required = false) MultipartFile imageFileEnglish,
            @RequestPart(value = "videoFileEnglish", required = false) MultipartFile videoFileEnglish,
            @RequestPart(value = "imageFileDutch", required = false) MultipartFile imageFileDutch,
            @RequestPart(value = "videoFileDutch", required = false) MultipartFile videoFileDutch,
            @RequestPart(value = "imageFileGerman", required = false) MultipartFile imageFileGerman,
            @RequestPart(value = "videoFileGerman", required = false) MultipartFile videoFileGerman,
            @RequestPart(value = "imageFileFrench", required = false) MultipartFile imageFileFrench,
            @RequestPart(value = "videoFileFrench", required = false) MultipartFile videoFileFrench) {

        try {
            Map<String, String> mediaPaths = new HashMap<>();
            mediaPaths.putAll(GlobalService.saveMedia(imageFileEnglish, videoFileEnglish, uploadDirImage,
                    uploadDirVideo, "English"));
            mediaPaths.putAll(
                    GlobalService.saveMedia(imageFileDutch, videoFileDutch, uploadDirImage, uploadDirVideo, "Dutch"));
            mediaPaths.putAll(GlobalService.saveMedia(imageFileGerman, videoFileGerman, uploadDirImage, uploadDirVideo,
                    "German"));
            mediaPaths.putAll(GlobalService.saveMedia(imageFileFrench, videoFileFrench, uploadDirImage, uploadDirVideo,
                    "French"));
            System.out.println("kijken " + mediaPaths);

            componentDTO.setImagePathEnglish(mediaPaths.get("imagePathEnglish"));
            componentDTO.setVideoPathEnglish(mediaPaths.get("videoPathEnglish"));
            componentDTO.setImagePathDutch(mediaPaths.get("imagePathDutch"));
            componentDTO.setVideoPathDutch(mediaPaths.get("videoPathDutch"));
            componentDTO.setImagePathGerman(mediaPaths.get("imagePathGerman"));
            componentDTO.setVideoPathGerman(mediaPaths.get("videoPathGerman"));
            componentDTO.setImagePathFrench(mediaPaths.get("imagePathFrench"));
            componentDTO.setVideoPathFrench(mediaPaths.get("videoPathFrench"));

            Component createdComponent = componentService.createComponent(componentDTO);

            Map<String, Object> response = new HashMap<>();
            response.put("component", createdComponent);
            response.putAll(mediaPaths);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Error creating component: " + e.getMessage()));
        }
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<?> getComponentsByModule(@PathVariable Long id,
            @RequestHeader("Accept-Language") String lang) {
        try {
            List<ComponentShowDTO> components = componentService.getComponentsByModule(id, lang);
            return ResponseEntity.ok(components);
        } catch (EntityNotFoundException e) {
            log.error("Components not found for module id: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error retrieving components for module id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getComponent(@PathVariable Long id,
            @RequestHeader("Accept-Language") String lang) {
        try {
            ComponentShowDTO component = componentService.getComponent(id, lang);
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

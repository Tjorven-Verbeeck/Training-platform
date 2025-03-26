package ap.periskal.backend.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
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
import ap.periskal.backend.service.GlobalService;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/component")
public class ComponentController {
    private final ComponentService componentService;
    private final GlobalService globalService;

    @Value("${upload.dir}/component/video")
    String uploadDirVideo;

    @Value("${upload.dir}/component/image")
    String uploadDirImage;

    public ComponentController(ComponentService componentService, GlobalService globalService) {
        this.componentService = componentService;
        this.globalService = globalService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> createComponentMedia(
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
            mediaPaths.putAll(globalService.saveMedia(imageFileEnglish, videoFileEnglish, uploadDirImage,
                    uploadDirVideo, "English"));
            mediaPaths.putAll(
                    globalService.saveMedia(imageFileDutch, videoFileDutch, uploadDirImage, uploadDirVideo, "Dutch"));
            mediaPaths.putAll(globalService.saveMedia(imageFileGerman, videoFileGerman, uploadDirImage, uploadDirVideo,
                    "German"));
            mediaPaths.putAll(globalService.saveMedia(imageFileFrench, videoFileFrench, uploadDirImage, uploadDirVideo,
                    "French"));
            System.out.println("test: " + mediaPaths);
            return ResponseEntity.ok(mediaPaths);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Error saving media: " + e.getMessage()));
        }
    }

    @PutMapping(consumes = "multipart/form-data")
    public ResponseEntity<Component> updateComponent(
            @RequestPart("component") ComponentDTO componentDTO,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestPart(value = "videoFile", required = false) MultipartFile videoFile) {
        try {
            Map<String, String> mediaPaths = globalService.saveMedia(imageFile, videoFile, uploadDirImage,
                    uploadDirVideo, "English");
            if (mediaPaths.containsKey("imagePath")) {
                componentDTO.setImagePathEnglish(mediaPaths.get("imagePath"));
            }
            if (mediaPaths.containsKey("videoPath")) {
                componentDTO.setVideoPathEnglish(mediaPaths.get("videoPath"));
            }

            Component updatedComponent = componentService.updateComponent(componentDTO);
            return ResponseEntity.ok(updatedComponent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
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
            // Save media and collect paths
            System.out.println("ik word gecalled");
            Map<String, String> mediaPaths = new HashMap<>();
            mediaPaths.putAll(globalService.saveMedia(imageFileEnglish, videoFileEnglish, uploadDirImage,
                    uploadDirVideo, "English"));
            mediaPaths.putAll(
                    globalService.saveMedia(imageFileDutch, videoFileDutch, uploadDirImage, uploadDirVideo, "Dutch"));
            mediaPaths.putAll(globalService.saveMedia(imageFileGerman, videoFileGerman, uploadDirImage, uploadDirVideo,
                    "German"));
            mediaPaths.putAll(globalService.saveMedia(imageFileFrench, videoFileFrench, uploadDirImage, uploadDirVideo,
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
    public ResponseEntity<List<ComponentShowDTO>> getComponentsByModule(@PathVariable Long id,
            @RequestHeader("Accept-Language") String lang) {
        List<ComponentShowDTO> components = componentService.getComponentsByModule(id, lang);
        if (components.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(components);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComponentShowDTO> getComponent(@PathVariable Long id,
            @RequestHeader("Accept-Language") String lang) {
        try {
            return ResponseEntity.ok(componentService.getComponent(id, lang));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}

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
            @RequestPart(value = "videoFileGerman", required = false) MultipartFile videoFileGerman) {

        try {
            // Save media files using GlobalService
            Map<String, String> mediaPathsEnglish = globalService.saveMedia(imageFileEnglish, videoFileEnglish,
                    uploadDirImage, uploadDirVideo);
            Map<String, String> mediaPathsDutch = globalService.saveMedia(imageFileDutch, videoFileDutch,
                    uploadDirImage, uploadDirVideo);
            Map<String, String> mediaPathsGerman = globalService.saveMedia(imageFileGerman, videoFileGerman,
                    uploadDirImage, uploadDirVideo);

            // Merge all media paths into a single response map
            Map<String, String> mediaPaths = new HashMap<>();
            mediaPaths.putAll(mediaPathsEnglish);
            mediaPaths.putAll(mediaPathsDutch);
            mediaPaths.putAll(mediaPathsGerman);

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
                    uploadDirVideo);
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
    public ResponseEntity<Component> createComponent(
            @RequestPart("component") ComponentDTO componentDTO,
            @RequestPart(value = "imageFileEnglish", required = false) MultipartFile imageFileEnglish,
            @RequestPart(value = "videoFileEnglish", required = false) MultipartFile videoFileEnglish,
            @RequestPart(value = "imageFileDutch", required = false) MultipartFile imageFileDutch,
            @RequestPart(value = "videoFileDutch", required = false) MultipartFile videoFileDutch,
            @RequestPart(value = "imageFileGerman", required = false) MultipartFile imageFileGerman,
            @RequestPart(value = "videoFileGerman", required = false) MultipartFile videoFileGerman) {

        try {
            // Save media using the GlobalService and get the media paths
            Map<String, String> mediaPathsEnglish = globalService.saveMedia(imageFileEnglish, videoFileEnglish,
                    uploadDirImage, uploadDirVideo);
            Map<String, String> mediaPathsDutch = globalService.saveMedia(imageFileDutch, videoFileDutch,
                    uploadDirImage, uploadDirVideo);
            Map<String, String> mediaPathsGerman = globalService.saveMedia(imageFileGerman, videoFileGerman,
                    uploadDirImage, uploadDirVideo);

            // Log the media paths
            System.out.println("English Media Paths: " + mediaPathsEnglish);
            System.out.println("Dutch Media Paths: " + mediaPathsDutch);
            System.out.println("German Media Paths: " + mediaPathsGerman);

            // Set the media paths on the componentDTO
            if (mediaPathsEnglish.containsKey("imagePath")) {
                componentDTO.setImagePathEnglish(mediaPathsEnglish.get("imagePath"));
            }
            if (mediaPathsEnglish.containsKey("videoPath")) {
                componentDTO.setVideoPathEnglish(mediaPathsEnglish.get("videoPath"));
            }

            if (mediaPathsDutch.containsKey("imagePath")) {
                componentDTO.setImagePathDutch(mediaPathsDutch.get("imagePath"));
            }
            if (mediaPathsDutch.containsKey("videoPath")) {
                componentDTO.setVideoPathDutch(mediaPathsDutch.get("videoPath"));
            }

            if (mediaPathsGerman.containsKey("imagePath")) {
                componentDTO.setImagePathGerman(mediaPathsGerman.get("imagePath"));
            }
            if (mediaPathsGerman.containsKey("videoPath")) {
                componentDTO.setVideoPathGerman(mediaPathsGerman.get("videoPath"));
            }

            // Create the component with updated media paths
            Component createdComponent = componentService.createComponent(componentDTO);
            System.out.println(createdComponent.toString());
            return ResponseEntity.ok(createdComponent);

        } catch (Exception e) {
            e.printStackTrace(); // Add logging for the error
            return ResponseEntity.badRequest().body(null);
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

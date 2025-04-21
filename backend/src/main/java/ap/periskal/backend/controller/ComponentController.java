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
import ap.periskal.backend.dto.EditComponentDTO;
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

    @Value("${upload.dir}/component/image")
    String uploadDirImage;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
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

        Map<String, String> mediaPaths = componentService.saveComponentMedia(imageFileEnglish, videoFileEnglish,
                imageFileDutch, videoFileDutch, imageFileGerman, videoFileGerman, imageFileFrench, videoFileFrench);
        return ResponseEntity.ok(mediaPaths);
    }

    @PutMapping(consumes = "multipart/form-data")
    public ResponseEntity<ComponentDTO> updateComponent(
            @RequestPart("component") ComponentDTO componentDTO,
            @RequestPart(value = "imageFileEnglish", required = false) MultipartFile imageFileEnglish,
            @RequestPart(value = "videoFileEnglish", required = false) MultipartFile videoFileEnglish,
            @RequestPart(value = "imageFileDutch", required = false) MultipartFile imageFileDutch,
            @RequestPart(value = "videoFileDutch", required = false) MultipartFile videoFileDutch,
            @RequestPart(value = "imageFileGerman", required = false) MultipartFile imageFileGerman,
            @RequestPart(value = "videoFileGerman", required = false) MultipartFile videoFileGerman,
            @RequestPart(value = "imageFileFrench", required = false) MultipartFile imageFileFrench,
            @RequestPart(value = "videoFileFrench", required = false) MultipartFile videoFileFrench) {

        Map<String, String> mediaPaths = componentService.saveComponentMedia(imageFileEnglish, videoFileEnglish,
                imageFileDutch, videoFileDutch, imageFileGerman, videoFileGerman, imageFileFrench, videoFileFrench);
        componentDTO.applyMediaPaths(mediaPaths);
        ComponentDTO updatedComponent = componentService.updateComponent(componentDTO);
        return ResponseEntity.ok(updatedComponent);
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

        Map<String, String> mediaPaths = componentService.saveComponentMedia(imageFileEnglish, videoFileEnglish,
                imageFileDutch, videoFileDutch, imageFileGerman, videoFileGerman, imageFileFrench, videoFileFrench);
        componentDTO.applyMediaPaths(mediaPaths);
        ComponentDTO createdComponent = componentService.createComponent(componentDTO);

        Map<String, Object> response = new HashMap<>();
        response.put("component", createdComponent);
        response.putAll(mediaPaths);

        return ResponseEntity.ok(response);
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
    public ResponseEntity<EditComponentDTO> getComponent(@PathVariable Long id,
            @RequestHeader("Accept-Language") String lang) throws FileReadException {

        EditComponentDTO component = componentService.getComponent(id);
        return ResponseEntity.ok(component);
    }
}

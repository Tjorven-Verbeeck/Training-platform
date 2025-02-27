package ap.periskal.backend.controller;

import ap.periskal.backend.service.ModuleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/videos")
public class VideoController {

    private final ModuleService videoService;

    public VideoController(ModuleService videoService) {
        this.videoService = videoService;
    }

    @PostMapping("/upload")
    public ResponseEntity<List<String>> uploadVideos(@RequestParam("video") List<MultipartFile> videoFiles) {
        try {

            List<String> uploadedFileNames = videoService.uploadVideos(videoFiles);
            return ResponseEntity.ok(uploadedFileNames);
        } catch (IOException e) {
            return ResponseEntity.status(500).body(List.of("Upload failed: " + e.getMessage()));
        }
    }
}

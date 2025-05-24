package ap.periskal.backend.controller;

import java.io.FileNotFoundException;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ComponentShowAdminDTO;
import ap.periskal.backend.dto.ComponentShowDTO;
import ap.periskal.backend.exception.io.FileReadException;
import ap.periskal.backend.exception.io.IOException;
import ap.periskal.backend.exception.notfound.NotFoundException;
import ap.periskal.backend.exception.validation.UnsupportedLanguageException;
import ap.periskal.backend.model.VideoStream;
import ap.periskal.backend.service.ComponentService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/component")
public class ComponentController {
    private final ComponentService componentService;

    String uploadDirVideo = System.getProperty("upload.dir") + "/component/video";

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

    @GetMapping("/{id}/video")
    public ResponseEntity<StreamingResponseBody> streamVideo(
            @PathVariable Long id,
            @RequestParam(name = "lang", defaultValue = "en") String lang,
            @RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader) {

        try {
            VideoStream vs = componentService.streamVideo(id, lang, rangeHeader);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(vs.mediaType);
            headers.set(HttpHeaders.ACCEPT_RANGES, "bytes");
            headers.setContentLength(vs.contentLength);
            headers.set("Connection", "keep-alive");
            headers.set("Keep-Alive", "timeout=60, max=100");

            boolean isPartialContent = (rangeHeader != null && !rangeHeader.isEmpty());

            if (isPartialContent) {
                headers.set(HttpHeaders.CONTENT_RANGE,
                        String.format("bytes %d-%d/%d", vs.rangeStart, vs.rangeEnd, vs.fileLength));
            }

            StreamingResponseBody safeBody = outputStream -> {
                try {
                    vs.body.writeTo(outputStream);
                    outputStream.flush();
                } catch (IOException e) {
                    if (e.getMessage() != null && (e.getMessage().contains("Broken pipe") ||
                            e.getMessage().contains("Connection reset") ||
                            e.getMessage().contains("aborted by the software"))) {
                        log.warn("Client aborted video stream: {}", e.getMessage());
                    } else {
                        log.error("I/O error while streaming video", e);
                        throw e;
                    }
                }
            };

            return ResponseEntity
                    .status(isPartialContent ? HttpStatus.PARTIAL_CONTENT : HttpStatus.OK)
                    .headers(headers)
                    .body(safeBody);

        } catch (NotFoundException e) {
            log.warn("Video not found: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (UnsupportedLanguageException e) {
            log.warn("Unsupported language requested: {}", e.getMessage());
            return ResponseEntity.badRequest().body(null);
        } catch (IOException e) {
            log.error("Error setting up video stream", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        } catch (Exception e) {
            log.error("Unexpected error streaming video", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

}

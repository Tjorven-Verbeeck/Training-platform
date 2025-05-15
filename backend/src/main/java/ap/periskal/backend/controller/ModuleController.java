package ap.periskal.backend.controller;

import ap.periskal.backend.service.ModuleService;
import ap.periskal.backend.dto.ActiveModuleDTO;
import ap.periskal.backend.dto.ModuleDTO;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/module")
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @PostMapping()
    public ResponseEntity<ModuleDTO> createModule(@RequestPart("module") ModuleDTO moduleDTO,
            @RequestParam(required = false) Map<String, MultipartFile> componentImages,
            @RequestParam(required = false) Map<String, MultipartFile> componentVideos,
            @RequestParam(required = false) Map<String, MultipartFile> questionImages) throws Exception {
        log.info("Received images: {}", componentImages);
        log.info("Received videos: {}", componentVideos);
        ModuleDTO createdModule = moduleService.createModule(moduleDTO, componentImages, componentVideos,
                questionImages);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdModule);
    }

    @PutMapping()
    public ResponseEntity<ModuleDTO> updateModule(@RequestPart("module") ModuleDTO moduleDTO,
            @RequestParam(required = false) Map<String, MultipartFile> componentImages,
            @RequestParam(required = false) Map<String, MultipartFile> componentVideos,
            @RequestParam(required = false) Map<String, MultipartFile> questionImages) throws Exception {
        ModuleDTO updatedModule = moduleService.updateModule(moduleDTO, componentImages, componentVideos,
                questionImages);
        return ResponseEntity.ok(updatedModule);
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<List<ModuleDTO>> getAllModuleForTraining(@PathVariable Long id) {
        List<ModuleDTO> modules = moduleService.getModulesForTraining(id);
        return ResponseEntity.ok(modules);
    }

    @GetMapping("/active/{id}")
    public ResponseEntity<List<ActiveModuleDTO>> getActiveModuleForTraining(@PathVariable Long id,
            @RequestHeader("Accept-Language") String language, Principal principal) {
        String userId = principal.getName();
        List<ActiveModuleDTO> modules = moduleService.getActiveModulesForTraining(id, language, userId);
        return ResponseEntity.ok(modules);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModuleDTO> getModule(@PathVariable Long id) {
        ModuleDTO module = moduleService.getModuleDTO(id);
        return ResponseEntity.ok(module);
    }
}

package ap.periskal.backend.controller;

import ap.periskal.backend.service.ModuleService;
import ap.periskal.backend.dto.ActiveModuleDTO;
import ap.periskal.backend.dto.ModuleDTO;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/module")
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @PostMapping()
    public ResponseEntity<ModuleDTO> createModule(@RequestBody ModuleDTO moduleDTO) {
        ModuleDTO createdModule = moduleService.createModule(moduleDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdModule);
    }

    @PutMapping()
    public ResponseEntity<ModuleDTO> updateModule(@RequestBody ModuleDTO moduleDTO) {
        ModuleDTO updatedModule = moduleService.updateModule(moduleDTO);
        return ResponseEntity.ok(updatedModule);
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<List<ModuleDTO>> getAllModuleForTraining(@PathVariable Long id) {
        List<ModuleDTO> modules = moduleService.getModulesForTraining(id);
        return ResponseEntity.ok(modules);
    }

    @GetMapping("/active/{id}")
    public ResponseEntity<List<ActiveModuleDTO>> getActiveModuleForTraining(@PathVariable Long id,
            @RequestHeader("Accept-Language") String language) {
        try {
            List<ActiveModuleDTO> modules = moduleService.getActiveModulesForTraining(id, language);
            return ResponseEntity.ok(modules);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModuleDTO> getModule(@PathVariable Long id) {
        ModuleDTO module = moduleService.getModuleDTO(id);
        return ResponseEntity.ok(module);
    }
}

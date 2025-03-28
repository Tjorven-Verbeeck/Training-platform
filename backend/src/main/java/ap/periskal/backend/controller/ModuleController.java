package ap.periskal.backend.controller;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.service.ModuleService;
import jakarta.persistence.EntityNotFoundException;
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
        try {
            ModuleDTO createdModule = moduleService.createModule(moduleDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdModule);

        } catch (IllegalArgumentException e) {
            log.error("Invalid module data: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            log.error("Training not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error creating module: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @PutMapping()
    public ResponseEntity<ModuleDTO> updateModule(@RequestBody ModuleDTO moduleDTO) {
        try {
            ModuleDTO updatedModule = moduleService.updateModule(moduleDTO);
            return ResponseEntity.ok(updatedModule);
        } catch (IllegalArgumentException e) {
            log.error("Invalid module data: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            log.error("Module not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error updating module: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<List<ModuleDTO>> getAllModuleForTraining(@PathVariable Long id) {
        try {
            List<ModuleDTO> modules = moduleService.getModulesForTraining(id);
            return ResponseEntity.ok(modules);
        } catch (EntityNotFoundException e) {
            log.error("Modules not found for training id {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error retrieving modules for training id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModuleDTO> getModule(@PathVariable Long id) {
        try {
            ModuleDTO module = moduleService.getModuleDTO(id);
            return ResponseEntity.ok(module);
        } catch (EntityNotFoundException e) {
            log.error("Module not found with id {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error retrieving module with id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }
}

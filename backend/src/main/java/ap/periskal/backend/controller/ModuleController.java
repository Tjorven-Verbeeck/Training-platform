package ap.periskal.backend.controller;

import ap.periskal.backend.service.ModuleService;
import ap.periskal.backend.dto.ModuleDTO;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/module")
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @PutMapping()
    public ResponseEntity<ModuleDTO> updateModule(@RequestBody ModuleDTO moduleDTO) {
        try {
            ModuleDTO updatedModule = moduleService.updateModule(moduleDTO);
            return ResponseEntity.ok(updatedModule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<List<ModuleDTO>> getAllModuleForTraining(@PathVariable Long id) {
        try {
            List<ModuleDTO> modules = moduleService.getModulesForTraining(id)
                .stream()
                .map(moduleService::convertToDTO)
                .collect(Collectors.toList());
            return ResponseEntity.ok(modules);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModuleDTO> getModule(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(moduleService.getModuleDTO(id));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
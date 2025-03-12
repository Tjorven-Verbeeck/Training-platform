package ap.periskal.backend.controller;

import ap.periskal.backend.service.ModuleService;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Module;

import java.util.List;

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

    @PostMapping()
    public ResponseEntity<Module> createModule(@RequestBody ModuleDTO moduleDTO) {
        try {
            Module newModule = moduleService.saveModule(moduleDTO);
            return ResponseEntity.ok(newModule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PutMapping()
    public ResponseEntity<Module> updateModule(@RequestBody ModuleDTO moduleDTO) {
        try {
            Module updatedModule = moduleService.saveModule(moduleDTO);
            return ResponseEntity.ok(updatedModule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/all/{id}")
    public ResponseEntity<List<Module>> getAllModuleForTraining(@PathVariable Long id) {
        try {
            List<Module> modules = moduleService.getModulesForTraining(id);
            return ResponseEntity.ok(modules);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Module> getModule(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(moduleService.getModule(id));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
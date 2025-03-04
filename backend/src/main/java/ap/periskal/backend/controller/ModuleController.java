package ap.periskal.backend.controller;

import ap.periskal.backend.service.ModuleService;

import ap.periskal.backend.model.Module;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/module")
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @PostMapping
    public ResponseEntity<Module> createModule(@RequestParam String title, @RequestParam long trainingId) {
        try {
            Module module = moduleService.createModule(title, trainingId);
            return ResponseEntity.ok(module);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping()
    public ResponseEntity<List<Module>> getAllTraining() {
        List<Module> result = moduleService.getAllModule();
        return ResponseEntity.ok(result);
    }
}

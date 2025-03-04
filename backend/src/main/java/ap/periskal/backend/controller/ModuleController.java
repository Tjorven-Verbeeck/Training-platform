package ap.periskal.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mysql.cj.protocol.x.Ok;

import ap.periskal.backend.model.Module;
import ap.periskal.backend.service.ModuleService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/module")
public class ModuleController {
    private ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<List<Module>> getAllModuleForTraining(@PathVariable Long id) {
        return ResponseEntity.ok(moduleService.getModulesForTraining(id));
    }

}

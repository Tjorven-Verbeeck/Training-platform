package ap.periskal.backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;

@Service
public class ModuleService {

    private ModuleRepository moduleRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    public Module createModule(ModuleDTO moduleDTO) throws Exception {
        if (moduleDTO.getName() == null || moduleDTO.getName().isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be empty");
        }
        if (moduleDTO.getDescription() == null || moduleDTO.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Module description cannot be empty");
        }
        if (moduleDTO.getTraining() == null) {
            throw new IllegalArgumentException("Module must be associated with a training");
        }

        Module module = Module.builder()
                .name(moduleDTO.getName())
                .active(moduleDTO.isActive())
                .description(moduleDTO.getDescription())
                .components(moduleDTO.getComponents())
                .training(moduleDTO.getTraining())
                .build();
        return module;
    }

    public List<Module> getModulesForTraining(Long id) {
        List<Module> modules = moduleRepository.findByTraining_id(id);
        if (modules == null || modules.isEmpty()) {
            throw new IllegalArgumentException("No modules found for training ID: " + id);
        }
        return modules;
    }

    public Module getModule(Long id) throws Exception {
        Optional<Module> moduleOptional = moduleRepository.findById(id);
        if (moduleOptional.isEmpty()) {
            throw new Exception("Training not found.");
        }
        return moduleOptional.get();

    }

}

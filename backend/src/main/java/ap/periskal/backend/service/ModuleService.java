package ap.periskal.backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;

@Service
public class ModuleService {

    private ModuleRepository moduleRepository;
    private TrainingRepository trainingRepository;

    public ModuleService(ModuleRepository moduleRepository, TrainingRepository trainingRepository) {
        this.moduleRepository = moduleRepository;
        this.trainingRepository = trainingRepository;
    }

    public Module saveModule(ModuleDTO moduleDTO) throws Exception {
        if (moduleDTO.getName() == null || moduleDTO.getName().isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be empty");
        }
        if (moduleDTO.getDescription() == null || moduleDTO.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Module description cannot be empty");
        }

        Module module;
        if (moduleDTO.getId() != null) {
            module = moduleRepository.findById(moduleDTO.getId())
                    .orElseThrow(() -> new Exception("Module not found with ID: " + moduleDTO.getId()));
            module.setName(moduleDTO.getName());
            module.setActive(moduleDTO.isActive());
            module.setDescription(moduleDTO.getDescription());
            module.setComponents(moduleDTO.getComponents());
            
            return moduleRepository.save(module);
        } else {

            Training training = trainingRepository.findById(moduleDTO.getTrainingID())
                .orElseThrow(() -> new Exception("Training not found with ID: " + moduleDTO.getTrainingID()));

            module = Module.builder()
            .name(moduleDTO.getName())
            .active(moduleDTO.isActive())
            .description(moduleDTO.getDescription())
            .components(moduleDTO.getComponents())
            .training(training)
            .build();

            return module;
        }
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

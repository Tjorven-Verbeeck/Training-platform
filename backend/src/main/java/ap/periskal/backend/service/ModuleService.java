package ap.periskal.backend.service;

import java.util.List;
import java.util.stream.Collectors;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;

@Slf4j
@Service
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final TrainingRepository trainingRepository;

    public ModuleService(ModuleRepository moduleRepository, TrainingRepository trainingRepository) {
        this.moduleRepository = moduleRepository;
        this.trainingRepository = trainingRepository;
    }

    public ModuleDTO updateModule(ModuleDTO moduleDTO) {
        validateModuleDTO(moduleDTO);

        Module module = moduleRepository.findById(moduleDTO.getId())
            .orElseThrow(() -> {
                String message = "Module not found with ID: " + moduleDTO.getId();
                log.error(message);
                return new EntityNotFoundException(message);
            });

        module.setName(moduleDTO.getName());
        module.setActive(moduleDTO.isActive());
        module.setDescription(moduleDTO.getDescription());

        Module savedModule = moduleRepository.save(module);
        return convertToDTO(savedModule);
    }

    public ModuleDTO createModule(ModuleDTO moduleDTO) {
        validateModuleDTO(moduleDTO);

        if (moduleDTO.getTrainingID() == null) {
            log.warn("Training ID is null");
            throw new IllegalArgumentException("Training ID cannot be null");
        }

        Training training = trainingRepository.findById(moduleDTO.getTrainingID())
            .orElseThrow(() -> {
                String message = "Training not found with ID: " + moduleDTO.getTrainingID();
                log.error(message);
                return new EntityNotFoundException(message);
            });

        Module module = Module.builder()
            .name(moduleDTO.getName())
            .description(moduleDTO.getDescription())
            .active(moduleDTO.isActive())
            .training(training)
            .build();

        if (moduleDTO.getComponents() != null && !moduleDTO.getComponents().isEmpty()) {
            List<Component> components = moduleDTO.getComponents().stream()
                .map(componentDTO -> Component.builder()
                    .text(componentDTO.getText())
                    .active(componentDTO.isActive())
                    .imagePath(componentDTO.getImagePath())
                    .videoPath(componentDTO.getVideoPath())
                    .module(module)
                    .build())
                .collect(Collectors.toList());
            module.setComponents(components);
        }

        Module savedModule = moduleRepository.save(module);
        return convertToDTO(savedModule);
    }

    public List<ModuleDTO> getModulesForTraining(Long id) {
        List<Module> modules = moduleRepository.findByTraining_id(id);
        if (modules == null || modules.isEmpty()) {
            String message = "No modules found for training ID: " + id;
            log.warn(message);
            throw new EntityNotFoundException(message);
        }
        return modules.stream()
                      .map(this::convertToDTO)
                      .collect(Collectors.toList());
    }

    public ModuleDTO getModuleDTO(Long id) {
        Module module = moduleRepository.findById(id)
            .orElseThrow(() -> {
                String message = "Module not found with ID: " + id;
                log.error(message);
                return new EntityNotFoundException(message);
            });
        return convertToDTO(module);
    }

    private ModuleDTO convertToDTO(Module module) {
        return ModuleDTO.builder()
            .id(module.getId())
            .active(module.getActive())
            .name(module.getName())
            .description(module.getDescription())
            .trainingID(module.getTraining().getId())
            .components(module.getComponents().stream()
                .map(component -> ComponentDTO.builder()
                    .id(component.getId())
                    .text(component.getText())
                    .active(component.getActive())
                    .imagePath(component.getImagePath())
                    .videoPath(component.getVideoPath())
                    .build())
                .collect(Collectors.toList()))
            .build();
    }

    private void validateModuleDTO(ModuleDTO moduleDTO) {
        if (moduleDTO.getName() == null || moduleDTO.getName().isEmpty()) {
            log.warn("Module name is empty");
            throw new IllegalArgumentException("Module name cannot be empty");
        }
        if (moduleDTO.getDescription() == null || moduleDTO.getDescription().isEmpty()) {
            log.warn("Module description is empty");
            throw new IllegalArgumentException("Module description cannot be empty");
        }
    }
}

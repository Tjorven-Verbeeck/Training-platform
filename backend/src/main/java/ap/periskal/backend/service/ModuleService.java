package ap.periskal.backend.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.model.Training;

@Service
public class ModuleService {

    private ModuleRepository moduleRepository;
    private TrainingRepository trainingRepository;

    public ModuleService(ModuleRepository moduleRepository, TrainingRepository trainingRepository) {
        this.moduleRepository = moduleRepository;
        this.trainingRepository = trainingRepository;
    }

    public ModuleDTO updateModule(ModuleDTO moduleDTO) throws Exception {
        if (moduleDTO.getName() == null || moduleDTO.getName().isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be empty");
        }
        if (moduleDTO.getDescription() == null || moduleDTO.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Module description cannot be empty");
        }

        Module module = moduleRepository.findById(moduleDTO.getId())
            .orElseThrow(() -> new Exception("Module not found with ID: " + moduleDTO.getId()));

        module.setName(moduleDTO.getName());
        module.setActive(moduleDTO.isActive());
        module.setDescription(moduleDTO.getDescription());

        if (moduleDTO.getComponents() != null && !moduleDTO.getComponents().isEmpty()) {
            List<Component> updatedComponents = new ArrayList<>();

            for (ComponentDTO componentDTO : moduleDTO.getComponents()) {
                Optional<Component> existingComponent = module.getComponents().stream()
                    .filter(c -> c.getId() != null && c.getId().equals(componentDTO.getId()))
                    .findFirst();

                if (existingComponent.isPresent()) {
                    Component component = existingComponent.get();
                    component.setText(componentDTO.getText());
                    component.setActive(componentDTO.isActive());
                    component.setImagePath(componentDTO.getImagePath());
                    component.setVideoPath(componentDTO.getVideoPath());
                    updatedComponents.add(component);
                } else {
                    Component newComponent = Component.builder()
                        .text(componentDTO.getText())
                        .active(componentDTO.isActive())
                        .imagePath(componentDTO.getImagePath())
                        .videoPath(componentDTO.getVideoPath())
                        .build();
                    newComponent.setModule(module);
                    updatedComponents.add(newComponent);
                }
            }

            module.setComponents(updatedComponents);
        }

        Module savedModule = moduleRepository.save(module);
        return convertToDTO(savedModule);
    }

    public ModuleDTO createModule(ModuleDTO moduleDTO) throws Exception {
        if (moduleDTO.getName() == null || moduleDTO.getName().isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be empty");
        }
        if (moduleDTO.getDescription() == null || moduleDTO.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Module description cannot be empty");
        }
        if (moduleDTO.getTrainingID() == null) {
            throw new IllegalArgumentException("Training ID cannot be null");
        }

        Training training = trainingRepository.findById(moduleDTO.getTrainingID())
            .orElseThrow(() -> new Exception("Training not found with ID: " + moduleDTO.getTrainingID()));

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
            throw new IllegalArgumentException("No modules found for training ID: " + id);
        }
        return modules.stream()
                      .map(this::convertToDTO)
                      .collect(Collectors.toList());
    }

    public ModuleDTO getModuleDTO(Long id) throws Exception {
        Module module = moduleRepository.findById(id)
            .orElseThrow(() -> new Exception("Module not found."));
        return convertToDTO(module);
    }

    public ModuleDTO convertToDTO(Module module) {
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
}

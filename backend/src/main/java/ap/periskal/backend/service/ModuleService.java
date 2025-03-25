package ap.periskal.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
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
        if (moduleDTO.getName() == null) {
            throw new IllegalArgumentException("Module name cannot be empty");
        }
        if (moduleDTO.getDescription() == null) {
            throw new IllegalArgumentException("Module description cannot be empty");
        }

        Module module = moduleRepository.findById(moduleDTO.getId())
                .orElseThrow(() -> new Exception("Module not found with ID: " + moduleDTO.getId()));

        module.setName(moduleDTO.getName());
        module.setActive(moduleDTO.isActive());
        module.setDescription(moduleDTO.getDescription());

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
                            .textEnglish(componentDTO.getTextEnglish())
                            .active(componentDTO.isActive())
                            .imagePathEnglish(componentDTO.getImagePathEnglish())
                            .videoPathEnglish(componentDTO.getVideoPathEnglish())
                            .textDutch(componentDTO.getTextDutch())
                            .imagePathDutch(componentDTO.getImagePathDutch())
                            .videoPathDutch(componentDTO.getVideoPathDutch())
                            .textGerman(componentDTO.getTextGerman())
                            .imagePathGerman(componentDTO.getImagePathGerman())
                            .videoPathGerman(componentDTO.getVideoPathGerman())
                            .textFrench(componentDTO.getTextFrench())
                            .imagePathFrench(componentDTO.getImagePathFrench())
                            .videoPathFrench(componentDTO.getVideoPathFrench())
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
                                .textEnglish(component.getTextEnglish())
                                .active(component.getActive())
                                .imagePathEnglish(component.getImagePathEnglish())
                                .videoPathEnglish(component.getVideoPathEnglish())
                                .textDutch(component.getTextDutch())
                                .imagePathDutch(component.getImagePathDutch())
                                .videoPathDutch(component.getVideoPathDutch())
                                .textGerman(component.getTextGerman())
                                .imagePathGerman(component.getImagePathGerman())
                                .videoPathGerman(component.getVideoPathGerman())
                                .textFrench(component.getTextFrench())
                                .imagePathFrench(component.getImagePathFrench())
                                .videoPathFrench(component.getVideoPathFrench())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}

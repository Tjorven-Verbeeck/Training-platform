package ap.periskal.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.ActiveModuleDTO;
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
        if (moduleDTO.getNameEnglish() == null || moduleDTO.getNameEnglish().isEmpty()) {
            throw new IllegalArgumentException("English module name cannot be empty");
        }
        if (moduleDTO.getDescriptionEnglish() == null || moduleDTO.getDescriptionEnglish().isEmpty()) {
            throw new IllegalArgumentException("English module description cannot be empty");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameDutch(), moduleDTO.getDescriptionDutch())) {
            throw new IllegalArgumentException("Both name and description must be filled or both empty for Dutch");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameGerman(), moduleDTO.getDescriptionGerman())) {
            throw new IllegalArgumentException("Both name and description must be filled or both empty for German");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameFrench(), moduleDTO.getDescriptionFrench())) {
            throw new IllegalArgumentException("Both name and description must be filled or both empty for French");
        }

        Module module = moduleRepository.findById(moduleDTO.getId())
                .orElseThrow(() -> new Exception("Module not found with ID: " + moduleDTO.getId()));

        module.setNameEnglish(moduleDTO.getNameEnglish());
        module.setDescriptionEnglish(moduleDTO.getDescriptionEnglish());
        module.setNameDutch(moduleDTO.getNameDutch());
        module.setDescriptionDutch(moduleDTO.getDescriptionDutch());
        module.setNameGerman(moduleDTO.getNameGerman());
        module.setDescriptionGerman(moduleDTO.getDescriptionGerman());
        module.setNameFrench(moduleDTO.getNameFrench());
        module.setDescriptionFrench(moduleDTO.getDescriptionFrench());
        module.setActive(moduleDTO.isActive());

        Module savedModule = moduleRepository.save(module);
        return convertToDTO(savedModule);
    }

    public ModuleDTO createModule(ModuleDTO moduleDTO) throws Exception {
        if (moduleDTO.getNameEnglish() == null || moduleDTO.getNameEnglish().isEmpty()) {
            throw new IllegalArgumentException("English module name cannot be empty");
        }
        if (moduleDTO.getDescriptionEnglish() == null || moduleDTO.getDescriptionEnglish().isEmpty()) {
            throw new IllegalArgumentException("English module description cannot be empty");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameDutch(), moduleDTO.getDescriptionDutch())) {
            throw new IllegalArgumentException("Both name and description must be filled or both empty for Dutch");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameGerman(), moduleDTO.getDescriptionGerman())) {
            throw new IllegalArgumentException("Both name and description must be filled or both empty for German");
        }
        if (!isLanguageFieldsValid(moduleDTO.getNameFrench(), moduleDTO.getDescriptionFrench())) {
            throw new IllegalArgumentException("Both name and description must be filled or both empty for French");
        }
        if (moduleDTO.getTrainingID() == null) {
            throw new IllegalArgumentException("Training ID cannot be null");
        }

        Training training = trainingRepository.findById(moduleDTO.getTrainingID())
                .orElseThrow(() -> new Exception("Training not found with ID: " + moduleDTO.getTrainingID()));

        Module module = Module.builder()
                .nameEnglish(moduleDTO.getNameEnglish())
                .descriptionEnglish(moduleDTO.getDescriptionEnglish())
                .nameGerman(moduleDTO.getNameGerman())
                .descriptionGerman(moduleDTO.getDescriptionGerman())
                .nameFrench(moduleDTO.getNameFrench())
                .descriptionFrench(moduleDTO.getDescriptionFrench())
                .nameDutch(moduleDTO.getNameDutch())
                .descriptionDutch(moduleDTO.getDescriptionDutch())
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

    public List<ActiveModuleDTO> getActiveModulesForTraining(Long id, String lang) {
        List<Module> modules = moduleRepository.findByTraining_IdAndActiveTrue(id);
        if (modules == null || modules.isEmpty()) {
            throw new IllegalArgumentException("No modules found for training ID: " + id);
        }
        return modules.stream()
                .map(module -> convertToActiveDTO(module, lang))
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
                .nameEnglish(module.getNameEnglish())
                .descriptionEnglish(module.getDescriptionEnglish())
                .nameGerman(module.getNameGerman())
                .descriptionGerman(module.getDescriptionGerman())
                .nameFrench(module.getNameFrench())
                .descriptionFrench(module.getDescriptionFrench())
                .nameDutch(module.getNameDutch())
                .descriptionDutch(module.getDescriptionDutch())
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

    public ActiveModuleDTO convertToActiveDTO(Module module, String lang) {
        String name = "";
        String description = "";

        switch (lang) {
            case "nl":
                name = module.getNameDutch();
                description = module.getDescriptionDutch();
                break;
            case "de":
                name = module.getNameGerman();
                description = module.getDescriptionGerman();
                break;
            case "fr":
                name = module.getNameFrench();
                description = module.getDescriptionFrench();
                break;
            case "en":
                name = module.getNameEnglish();
                description = module.getDescriptionEnglish();
                break;

            default:
                name = module.getNameEnglish();
                description = module.getDescriptionEnglish();
                break;
        }
        return ActiveModuleDTO.builder()
                .id(module.getId())
                .active(module.getActive())
                .name(name)
                .description(description)
                .trainingID(module.getTraining().getId())
                .build();

    }

    private boolean isLanguageFieldsValid(String name, String description) {
        boolean isNameFilled = name != null && !name.isEmpty();
        boolean isDescriptionFilled = description != null && !description.isEmpty();
        return isNameFilled == isDescriptionFilled;
    }
}

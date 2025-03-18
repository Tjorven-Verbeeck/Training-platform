package ap.periskal.backend.service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.ModuleRepository;


@Service
public class ModuleService {

    private ModuleRepository moduleRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    public Module updateModule(ModuleDTO moduleDTO) throws Exception {
        if (moduleDTO.getName() == null || moduleDTO.getName().isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be empty");
        }
        if (moduleDTO.getDescription() == null || moduleDTO.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Module description cannot be empty");
        }

        Module module;
        module = moduleRepository.findById(moduleDTO.getId())
            .orElseThrow(() -> new Exception("Module not found with ID: " + moduleDTO.getId()));

        module.setName(moduleDTO.getName());
        module.setActive(moduleDTO.isActive());
        module.setDescription(moduleDTO.getDescription());

        if (moduleDTO.getComponents() != null && moduleDTO.getComponents().isEmpty() == false) {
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
    
        return moduleRepository.save(module);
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
            throw new Exception("Module not found.");
        }
        return moduleOptional.get();
    }
}

package ap.periskal.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;

@Service
public class ModuleService {

    private ModuleRepository moduleRepository;
    private ComponentRepository componentRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    public Module createModule(ModuleDTO moduleDTO) throws Exception {
        Module module = Module.builder()
                .name(moduleDTO.getName())
                .active(moduleDTO.isActive())
                .description(moduleDTO.getDescription())
                .components(moduleDTO.getComponents())
                .training(moduleDTO.getTraining())
                .build();

        module = moduleRepository.save(module);

        if (moduleDTO.getComponents() != null && moduleDTO.getComponents().isEmpty() == false) {
            for (Component component : moduleDTO.getComponents()) {
                component.setModule(module);
            }
            componentRepository.saveAll(moduleDTO.getComponents());
        }

        return module;
    }

    public List<Module> getAllModule() {
        return moduleRepository.findAll();
    }
}

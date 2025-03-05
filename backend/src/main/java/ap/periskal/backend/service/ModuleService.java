package ap.periskal.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.ModuleRepository;

@Service
public class ModuleService {

    private ModuleRepository moduleRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    public Module createModule(ModuleDTO moduleDTO) throws Exception {
        if (moduleDTO.getTraining() == null) {
            throw new Exception("Training cannot be null");
        }

        Module module = Module.builder()
                .name(moduleDTO.getName())
                .components(moduleDTO.getComponents())
                .training(moduleDTO.getTraining())
                .build();

        return moduleRepository.save(module);
    }

    public List<Module> getAllModule() {
        return moduleRepository.findAll();
    }
}

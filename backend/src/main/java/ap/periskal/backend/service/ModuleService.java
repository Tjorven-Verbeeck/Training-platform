package ap.periskal.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ap.periskal.backend.repository.ModuleRepository;

import ap.periskal.backend.model.Module;

@Service
public class ModuleService {
    private ModuleRepository moduleRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    public List<Module> getModulesForTraining(long id) {
        List<Module> modules = moduleRepository.findByTraining_id(id);
        if (modules == null || modules.isEmpty()) {
            throw new IllegalArgumentException("No modules found for training ID: " + id);
        }
        return modules;
    }

}

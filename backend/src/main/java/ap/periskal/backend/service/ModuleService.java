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
        return moduleRepository.findByTraining_id(id);
    }

}

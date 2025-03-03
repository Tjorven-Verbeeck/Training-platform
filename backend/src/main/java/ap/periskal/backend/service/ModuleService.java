package ap.periskal.backend.service;

import org.springframework.stereotype.Service;

import ap.periskal.backend.repository.ModuleRepository;

@Service
public class ModuleService {

    private ModuleRepository moduleRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    public void createModule() {

    }

    public void addComponent() {

    }

}

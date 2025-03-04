package ap.periskal.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;

@Service
public class ModuleService {

    private ModuleRepository moduleRepository;
    private TrainingRepository trainingRepository;

    public ModuleService(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    public Module createModule(String name, long trainingId) throws Exception {
        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new Exception("Training not found with ID: " + trainingId));

        Module module = Module.builder()
                .name(name)
                .training(training)
                .build();

        return moduleRepository.save(module);
    }

    public List<Module> getAllModule() {
        return moduleRepository.findAll();
    }
}

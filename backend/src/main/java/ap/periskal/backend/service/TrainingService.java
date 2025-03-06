package ap.periskal.backend.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.TrainingRepository;

@Service
public class TrainingService {

    private TrainingRepository trainingRepository;
    private ModuleRepository moduleRepository;

    @Value("${upload.dir}/training/banner")
    private String uploadDirBanner;

    public TrainingService(TrainingRepository trainingRepository, ModuleRepository moduleRepository) {
        this.trainingRepository = trainingRepository;
        this.moduleRepository = moduleRepository;
    }

    public List<Training> getAllTraining() {
        return trainingRepository.findAll();
    }

    public Training createTraining(TrainingDTO trainingDTO, MultipartFile imageFile) throws Exception {
        if (imageFile != null && !imageFile.isEmpty()) {
            String bannerPath = GlobalService.createImage(imageFile, uploadDirBanner);
            trainingDTO.setBannerPath(bannerPath);
        }

        Training training = Training.builder()
                .active(trainingDTO.isActive())
                .name(trainingDTO.getName())
                .description(trainingDTO.getDescription())
                .bannerPath(trainingDTO.getBannerPath())
                .modules(new ArrayList<>())
                .build();

        training = trainingRepository.save(training);

        if (trainingDTO.getModules() != null && trainingDTO.getModules().isEmpty() == false) {
            for (Module module : trainingDTO.getModules()) {
                module.setTraining(training);
            }
            try {
                moduleRepository.saveAll(trainingDTO.getModules());
                // training.getModules().addAll(trainingDTO.getModules());
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        return training;
        // return trainingRepository.save(training);
    }

    public void saveImage(Long id, MultipartFile imageFile) throws Exception {

        Optional<Training> trainingOptional = trainingRepository.findById(id);
        if (trainingOptional.isEmpty()) {
            throw new Exception("Training with id " + id + " was not found.");
        }
        Training training = trainingOptional.get();

        String filePath = GlobalService.createImage(imageFile, uploadDirBanner);

        training.setBannerPath(filePath);
        trainingRepository.save(training);
    }

    public void deleteTraining(Long id) {
        if (id < 0) {
            throw new IllegalArgumentException("invalid trainingId: " + id);
        } else if (trainingRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("cannot find training with id: " + id);
        }
        trainingRepository.deleteById(id);
        ;
    }
}

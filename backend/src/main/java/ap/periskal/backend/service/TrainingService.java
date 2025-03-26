package ap.periskal.backend.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.ComponentDTO;
import ap.periskal.backend.dto.ModuleDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.TrainingRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TrainingService {

    private final TrainingRepository trainingRepository;

    @Value("${upload.dir}/training/banner")
    private String uploadDirBanner;

    public TrainingService(TrainingRepository trainingRepository) {
        this.trainingRepository = trainingRepository;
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
                .build();

        if (trainingDTO.getModules() != null && !trainingDTO.getModules().isEmpty()) {
            List<Module> modules = new ArrayList<>();
            for (ModuleDTO moduleDTO : trainingDTO.getModules()) {
                Module module = Module.builder()
                    .name(moduleDTO.getName())
                    .description(moduleDTO.getDescription())
                    .active(moduleDTO.isActive())
                    .build();

                module.setTraining(training);

                if (moduleDTO.getComponents() != null && !moduleDTO.getComponents().isEmpty()) {
                    List<Component> components = new ArrayList<>();
                    for (ComponentDTO componentDTO : moduleDTO.getComponents()) {
                        Component component = Component.builder()
                            .text(componentDTO.getText())
                            .active(componentDTO.isActive())
                            .imagePath(componentDTO.getImagePath())
                            .videoPath(componentDTO.getVideoPath())
                            .build();
                        component.setModule(module);
                        components.add(component);
                    }
                    module.setComponents(components);
                }
                modules.add(module);
            }
            training.setModules(modules);
        }

        return trainingRepository.save(training);
    }

    public List<TrainingBannerDTO> getAllTraining() {
        List<TrainingBannerDTO> trainings = trainingRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        if (trainings.isEmpty()) {
            String message = "No trainings found.";
            log.error(message);
            throw new EntityNotFoundException(message);
        }
        return trainings;
    }

    public Training updateTraining(Long id, Training updatedTraining, MultipartFile imageFile) throws Exception {
        Training existingTraining = trainingRepository.findById(id)
            .orElseThrow(() -> {
                String message = "Training not found with id: " + id;
                log.error(message);
                return new EntityNotFoundException(message);
            });

        existingTraining.setName(updatedTraining.getName());
        existingTraining.setDescription(updatedTraining.getDescription());
        existingTraining.setActive(updatedTraining.getActive());

        if (imageFile != null && !imageFile.isEmpty()) {
            String bannerPath = GlobalService.createImage(imageFile, uploadDirBanner);
            existingTraining.setBannerPath(bannerPath);
        }

        return trainingRepository.save(existingTraining);
    }

    public TrainingBannerDTO getTraining(Long id) {
        Training training = trainingRepository.findById(id)
                .orElseThrow(() -> {
                    String message = "Cannot find training with id: " + id;
                    log.error(message);
                    return new EntityNotFoundException(message);
                });
        return convertToDTO(training);
    }

    public List<TrainingBannerDTO> getActiveTrainingForUser() {
        List<TrainingBannerDTO> activeTrainings = trainingRepository.findByActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        if (activeTrainings.isEmpty()) {
            String message = "No active trainings found.";
            log.warn(message);
            throw new EntityNotFoundException(message);
        }
        return activeTrainings;
    }

    private TrainingBannerDTO convertToDTO(Training training) {
        String base64Image = null;

        if (training.getBannerPath() != null) {
            try {
                Path filePath = Paths.get(training.getBannerPath()).normalize();
                byte[] imageBytes = Files.readAllBytes(filePath);
                base64Image = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(imageBytes);
            } catch (Exception e) {
                log.error("Error converting image at {}: {}", training.getBannerPath(), e.getMessage(), e);
                base64Image = null;
            }
        }

        return new TrainingBannerDTO(
                training.getId(),
                training.getName(),
                training.getDescription(),
                base64Image,
                training.getActive());
    }
}

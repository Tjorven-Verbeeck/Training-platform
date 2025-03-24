package ap.periskal.backend.service;

import java.nio.file.Paths;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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

import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class TrainingService {

    private TrainingRepository trainingRepository;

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

        if (trainingDTO.getModules() != null && trainingDTO.getModules().isEmpty() == false) {
            List<Module> modules = new ArrayList<>();
            for (ModuleDTO moduleDTO : trainingDTO.getModules()) {
                Module module = Module.builder()
                    .name(moduleDTO.getName())
                    .description(moduleDTO.getDescription())
                    .active(moduleDTO.isActive())
                    .build();

                module.setTraining(training);

                if (moduleDTO.getComponents() != null && moduleDTO.getComponents().isEmpty() == false) {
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

    public void deleteTraining(Long id) {
        if (id < 0) {
            throw new IllegalArgumentException("invalid trainingId: " + id);
        } else if (trainingRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("cannot find training with id: " + id);
        }
        trainingRepository.deleteById(id);
        ;
    }

    public List<TrainingBannerDTO> getAllTraining() {
        return trainingRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Training updateTraining(Long id, Training updatedTraining, MultipartFile imageFile) throws Exception {
        Optional<Training> trainingOptional = trainingRepository.findById(id);
        if (trainingOptional.isEmpty()) {
            throw new Exception("Training not found.");
        }

        Training existingTraining = trainingOptional.get();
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
                .orElseThrow(() -> new IllegalArgumentException("Cannot find training with id: " + id));
        return convertToDTO(training);
    }

    public List<TrainingBannerDTO> getActiveTrainingForUser() {
        return trainingRepository.findByActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private TrainingBannerDTO convertToDTO(Training training) {
        String base64Image = null;

        if (training.getBannerPath() != null) {
            try {
                Path filePath = Paths.get(training.getBannerPath()).normalize();
                byte[] imageBytes = Files.readAllBytes(filePath);
                base64Image = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(imageBytes);
            } catch (Exception e) {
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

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
import ap.periskal.backend.dto.TrainingBannerAdminDTO;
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

    public Training createTraining(TrainingDTO trainingDTO, MultipartFile image) throws Exception {
        if (image != null && !image.isEmpty()) {
            trainingDTO.setBannerPath(GlobalService.createImage(image, uploadDirBanner));
        }

        Training training = Training.builder()
                .active(trainingDTO.isActive())
                .nameEnglish(trainingDTO.getNameEnglish())
                .descriptionEnglish(trainingDTO.getDescriptionEnglish())
                .bannerPath(trainingDTO.getBannerPath())
                .nameDutch(trainingDTO.getNameDutch())
                .descriptionDutch(trainingDTO.getDescriptionDutch())
                .nameGerman(trainingDTO.getNameGerman())
                .descriptionGerman(trainingDTO.getDescriptionGerman())
                .nameFrench(trainingDTO.getNameFrench())
                .descriptionFrench(trainingDTO.getDescriptionFrench())
                .modules(new ArrayList<>())
                .build();
        if (trainingDTO.getModules() != null && trainingDTO.getModules().isEmpty() == false) {
            List<Module> modules = new ArrayList<>();
            for (ModuleDTO moduleDTO : trainingDTO.getModules()) {
                Module module = Module.builder()
                        .nameEnglish(moduleDTO.getNameEnglish())
                        .descriptionEnglish(moduleDTO.getDescriptionEnglish())
                        .nameDutch(moduleDTO.getNameDutch())
                        .descriptionDutch(moduleDTO.getDescriptionDutch())
                        .nameGerman(moduleDTO.getNameGerman())
                        .descriptionGerman(moduleDTO.getDescriptionGerman())
                        .nameFrench(moduleDTO.getNameFrench())
                        .descriptionFrench(moduleDTO.getDescriptionFrench())
                        .active(moduleDTO.isActive())
                        .build();

                module.setTraining(training);

                if (moduleDTO.getComponents() != null && moduleDTO.getComponents().isEmpty() == false) {
                    List<Component> components = new ArrayList<>();
                    for (ComponentDTO componentDTO : moduleDTO.getComponents()) {
                        Component component = Component.builder()
                                .textEnglish(componentDTO.getTextEnglish())
                                .active(componentDTO.isActive())
                                .imagePathEnglish(componentDTO.getImagePathEnglish())
                                .videoPathEnglish(componentDTO.getVideoPathEnglish())
                                .textDutch(componentDTO.getTextDutch())
                                .imagePathDutch(componentDTO.getImagePathDutch())
                                .videoPathDutch(componentDTO.getVideoPathDutch())
                                .textGerman(componentDTO.getTextGerman())
                                .imagePathGerman(componentDTO.getImagePathGerman())
                                .videoPathGerman(componentDTO.getVideoPathGerman())
                                .textFrench(componentDTO.getTextFrench())
                                .imagePathFrench(componentDTO.getImagePathFrench())
                                .videoPathFrench(componentDTO.getVideoPathFrench())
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

    public List<TrainingBannerAdminDTO> getAllTraining() {
        return trainingRepository.findAll()
                .stream()
                .map(training -> convertToAdminBannerDTO(training))
                .collect(Collectors.toList());
    }

    public Training updateTraining(Long id, Training updatedTraining, MultipartFile imageFile) throws Exception {
        Optional<Training> trainingOptional = trainingRepository.findById(id);
        if (trainingOptional.isEmpty()) {
            throw new Exception("Training not found.");
        }

        Training existingTraining = trainingOptional.get();
        existingTraining.setNameEnglish(updatedTraining.getNameEnglish());
        existingTraining.setDescriptionEnglish(updatedTraining.getDescriptionEnglish());
        existingTraining.setActive(updatedTraining.getActive());

        if (imageFile != null && !imageFile.isEmpty()) {
            String bannerPath = GlobalService.createImage(imageFile, uploadDirBanner);
            existingTraining.setBannerPath(bannerPath);
        }

        return trainingRepository.save(existingTraining);
    }

    public TrainingBannerAdminDTO getTraining(Long id) {
        Training training = trainingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cannot find training with id: " + id));
        return convertToAdminBannerDTO(training);
    }

    private TrainingBannerDTO convertToDTO(Training training, String lang) {
        String name, description, bannerPath;

        switch (lang) {
            case "nl":
                if (training.getNameDutch() != null && !training.getNameDutch().isEmpty()) {
                    name = training.getNameDutch();
                    description = training.getDescriptionDutch();
                } else {
                    name = training.getNameEnglish();
                    description = training.getDescriptionEnglish();
                }

                break;
            case "de":
                if (training.getNameGerman() != null && !training.getNameGerman().isEmpty()) {
                    name = training.getNameGerman();
                    description = training.getDescriptionGerman();
                } else {
                    name = training.getNameEnglish();
                    description = training.getDescriptionEnglish();
                }

                break;
            case "fr":
                if (training.getNameFrench() != null && !training.getNameFrench().isEmpty()) {
                    name = training.getNameFrench();
                    description = training.getDescriptionFrench();
                } else {
                    name = training.getNameEnglish();
                    description = training.getDescriptionEnglish();
                }
                break;
            case "en":
            default:
                name = training.getNameEnglish();
                description = training.getDescriptionEnglish();
                break;
        }

        bannerPath = training.getBannerPath();
        return new TrainingBannerDTO(
                training.getId(),
                training.getActive(), name,
                description,
                loadBase64Image(bannerPath));
    }

    private TrainingBannerAdminDTO convertToAdminBannerDTO(Training training) {

        return new TrainingBannerAdminDTO(
                training.getId(),
                training.getActive(),
                training.getNameEnglish(),
                training.getDescriptionEnglish(),
                training.getNameDutch(),
                training.getDescriptionDutch(),
                training.getNameGerman(),
                training.getDescriptionGerman(),
                training.getNameFrench(),
                training.getDescriptionFrench(),
                loadBase64Image(training.getBannerPath()));
    }

    private String loadBase64Image(String path) {
        if (path == null) {
            return null;
        }
        try {
            Path filePath = Paths.get(path).normalize();
            byte[] imageBytes = Files.readAllBytes(filePath);
            return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            return null;
        }
    }

    public List<TrainingBannerDTO> getAllActiveTrainingForUser(String lang) {
        return trainingRepository.findByActiveTrue()
                .stream()
                .map(training -> convertToDTO(training, lang))
                .collect(Collectors.toList());
    }

    public TrainingBannerDTO getActiveTrainingForUser(Long id, String lang) {
        return trainingRepository.findByIdAndActiveTrue(id)
                .map(training -> convertToDTO(training, lang)).orElse(null);
    }
}

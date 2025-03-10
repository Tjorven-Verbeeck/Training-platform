package ap.periskal.backend.service;

import java.io.File;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.TrainingRepository;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class TrainingService {

    private TrainingRepository trainingRepository;
    @Value("${upload.dir}")
    private String uploadDir;

    public TrainingService(TrainingRepository trainingRepository) {
        this.trainingRepository = trainingRepository;
    }

    public Training saveTraining(Training training, MultipartFile imageFile) throws Exception {
        if (imageFile != null && !imageFile.isEmpty()) {
            String banner = createBanner(imageFile);
            training.setBannerPath(banner);
        }
        return trainingRepository.save(training);
    }

    public String createBanner(MultipartFile imageFile) throws Exception {

        String[] allowedExtensions = { ".jpg", ".jpeg", ".png", ".gif" };

        String fileName = imageFile.getOriginalFilename();
        if (!isValidFileType(fileName, allowedExtensions)) {
            throw new Exception("Invalid file type. Only image files are allowed.");
        }

        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        String filePath = uploadDir + fileName;
        File dest = new File(filePath);
        imageFile.transferTo(dest);

        return filePath;
    }

    public void saveImage(Long id, MultipartFile imageFile) throws Exception {

        Optional<Training> trainingOptional = trainingRepository.findById(id);
        if (trainingOptional.isEmpty()) {
            throw new Exception("Training with id " + id + " was not found.");
        }
        Training training = trainingOptional.get();

        String filePath = createBanner(imageFile);

        training.setBannerPath(filePath);
        trainingRepository.save(training);
    }

    private boolean isValidFileType(String fileName, String[] allowedExtensions) {
        for (String extension : allowedExtensions) {
            if (fileName.toLowerCase().endsWith(extension)) {
                return true;
            }
        }
        return false;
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
            String bannerPath = createBanner(imageFile);
            existingTraining.setBannerPath(bannerPath);
        }

        return trainingRepository.save(existingTraining);
    }

    public TrainingBannerDTO getTraining(Long id) {
        Training training = trainingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cannot find training with id: " + id));
        return convertToDTO(training);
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
                base64Image);
    }

}

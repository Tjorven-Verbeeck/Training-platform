package ap.periskal.backend.service;

import java.io.File;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.TrainingRepository;

@Service
public class TrainingService {

    private TrainingRepository trainingRepository;

    public TrainingService(TrainingRepository trainingRepository) {
        this.trainingRepository = trainingRepository;
    }

    public List<Training> getAllTraining() {
        return trainingRepository.findAll();
    }

    public void saveImage(Long id, MultipartFile imageFile) throws Exception {

        // Define the upload directory (change this path as needed)
        String uploadDir = "C:/projectSoftwarePhotos/";

        // Check if the training exists
        Optional<Training> trainingOptional = trainingRepository.findById(id);
        if (trainingOptional.isEmpty()) {
            throw new Exception("Training was not found.");
        }

        Training training = trainingOptional.get();

        // Create the upload directory if it does not exist
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        // Generate a unique filename
        String filePath = uploadDir + imageFile.getOriginalFilename();
        File dest = new File(filePath);
        imageFile.transferTo(dest);

        System.out.println(filePath);

        // Update training entity with image path
        training.setBannerPath(filePath);
        trainingRepository.save(training);
    }
}
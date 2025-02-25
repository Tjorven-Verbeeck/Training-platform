package ap.periskal.backend.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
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
        // String folder = "/projectSoftwarePhotos/";
        // byte[] bytes = imageFile.getBytes();
        // Path path = Paths.get(folder + imageFile.getOriginalFilename());
        // Files.write(path, bytes);
        // throw new UnsupportedOperationException("Unimplemented method 'saveImage'");

        // Define the upload directory (change this path as needed)
        String uploadDir = "${upload.dir:C:/projectSoftwarePhotos/}";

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

        // Update training entity with image path
        training.setBannerPath(filePath);
        trainingRepository.save(training);
    }
}
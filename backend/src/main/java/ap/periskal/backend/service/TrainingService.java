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

        String uploadDir = "C:/projectSoftwarePhotos/";

        Optional<Training> trainingOptional = trainingRepository.findById(id);
        if (trainingOptional.isEmpty()) {
            throw new Exception("Training was not found.");
        }

        Training training = trainingOptional.get();

        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        String filePath = uploadDir + imageFile.getOriginalFilename();
        File dest = new File(filePath);
        imageFile.transferTo(dest);

        System.out.println(filePath);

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

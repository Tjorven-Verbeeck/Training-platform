package ap.periskal.backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.model.Training;
import ap.periskal.backend.repository.TrainingRepository;

@Service
public class TrainingService {

    private TrainingRepository trainingRepository;

    private static final String UPLOAD_DIR_BANNER = System.getProperty("user.home") + "/training/banners/";

    // @Value("${upload.dir}")
    // private String uploadDir;

    public TrainingService(TrainingRepository trainingRepository) {
        this.trainingRepository = trainingRepository;
    }

    public List<Training> getAllTraining() {
        return trainingRepository.findAll();
    }

    public Training saveTraining(Training training, MultipartFile imageFile) throws Exception {
        if (imageFile != null && !imageFile.isEmpty()) {
            String banner = GlobalService.createImage(imageFile, UPLOAD_DIR_BANNER);
            training.setBannerPath(banner);
        }
        return trainingRepository.save(training);
    }

    public void saveImage(Long id, MultipartFile imageFile) throws Exception {

        Optional<Training> trainingOptional = trainingRepository.findById(id);
        if (trainingOptional.isEmpty()) {
            throw new Exception("Training with id " + id + " was not found.");
        }
        Training training = trainingOptional.get();

        String filePath = GlobalService.createImage(imageFile, UPLOAD_DIR_BANNER);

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

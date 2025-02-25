package ap.periskal.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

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

    public Training saveTraining(Training training) {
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
}

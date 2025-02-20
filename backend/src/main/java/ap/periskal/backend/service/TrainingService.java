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
}
package ap.periskal.backend.controllers;

import java.util.List;

import ap.periskal.backend.model.Training;
import ap.periskal.backend.service.TrainingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/training")
public class TrainingController {

    private TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @GetMapping()
    public List<Training> getAllTraining() {
        return trainingService.getAllTraining();
    }

}

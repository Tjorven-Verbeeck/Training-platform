package ap.periskal.backend.controller;

import java.util.List;

import ap.periskal.backend.model.Training;
import ap.periskal.backend.service.TrainingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
    public ResponseEntity<List<Training>> getAllTraining() {
        List<Training> result = trainingService.getAllTraining();
        return ResponseEntity.ok(result);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTraining(@PathVariable long id) {
        trainingService.deleteTraining(id);
        return ResponseEntity.noContent().build();

    }

}

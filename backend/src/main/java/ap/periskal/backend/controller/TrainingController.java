package ap.periskal.backend.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.service.TrainingService;

import java.util.List;

import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.model.Training;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/training")
public class TrainingController {

    private TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Training> createTraining(@RequestPart("training") TrainingDTO trainingdto,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile) {
        try {
            Training newTraining = trainingService.createTraining(trainingdto, imageFile);
            return ResponseEntity.ok(newTraining);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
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

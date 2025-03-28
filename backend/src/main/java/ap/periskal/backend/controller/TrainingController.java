package ap.periskal.backend.controller;

import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.service.TrainingService;

import java.util.List;

import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.model.Training;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/training")
public class TrainingController {

    private final TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<TrainingDTO> createTraining(@RequestPart("training") TrainingDTO trainingDTO,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile) {
        try {
            TrainingDTO newTraining = trainingService.createTraining(trainingDTO, imageFile);
            return ResponseEntity.status(HttpStatus.CREATED).body(newTraining);

        } catch (IllegalArgumentException e) {
            log.error("Invalid training data: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            log.error("Entity not found in createTraining: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error creating training: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @GetMapping()
    public ResponseEntity<List<TrainingBannerAdminDTO>> getAllTraining() {
        try {
            List<TrainingBannerAdminDTO> result = trainingService.getAllTraining();
            return ResponseEntity.ok(result);
        } catch (EntityNotFoundException e) {
            log.warn("No trainings found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error retrieving all trainings: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrainingBannerAdminDTO> getTraining(@PathVariable long id) {
        try {
            TrainingBannerAdminDTO result = trainingService.getTraining(id);
            return ResponseEntity.ok(result);

        } catch (EntityNotFoundException e) {
            log.error("Training not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error retrieving training with id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    // Negeer voor refactor
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTraining(@PathVariable Long id,
            @RequestPart("training") Training training,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile) {
        try {
            Training updated = trainingService.updateTraining(id, training, imageFile);
            return ResponseEntity.ok(updated);

        } catch (IllegalArgumentException e) {
            log.error("Invalid training data for update: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            log.error("Training not found in updateTraining: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error updating training with id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @GetMapping("/active")
    public ResponseEntity<List<TrainingBannerDTO>> getActiveTrainingForUser(
            @RequestHeader("Accept-Language") String language) {
        try {
            List<TrainingBannerDTO> result = trainingService.getActiveTrainingForUser(language);
            return ResponseEntity.ok(result);
        } catch (EntityNotFoundException e) {
            log.warn("No active trainings found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error retrieving active trainings: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }
}

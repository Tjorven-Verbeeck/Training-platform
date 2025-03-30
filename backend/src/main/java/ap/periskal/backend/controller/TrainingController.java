package ap.periskal.backend.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.service.TrainingService;

import java.util.List;

import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
import ap.periskal.backend.model.Training;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/training")
public class TrainingController {

    private final TrainingService trainingService;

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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTraining(@PathVariable long id) {
        try {
            trainingService.deleteTraining(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping()
    public ResponseEntity<List<TrainingBannerAdminDTO>> getAllTraining() {
        try {
            List<TrainingBannerAdminDTO> result = trainingService.getAllTraining();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrainingBannerAdminDTO> getTraining(@PathVariable long id) {
        try {
            TrainingBannerAdminDTO result = trainingService.getTraining(id);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateTraining(@PathVariable Long id, @RequestPart("training") Training training,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile) {
        try {
            trainingService.updateTraining(id, training, imageFile);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // @PreAuthorize("hasRole('ROLE_USER')")
    @GetMapping("/active")
    public ResponseEntity<List<TrainingBannerDTO>> getAllActiveTrainingForUser(
            @RequestHeader("Accept-Language") String language) {
        try {
            List<TrainingBannerDTO> result = trainingService.getAllActiveTrainingForUser(language);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/active/{id}")
    public ResponseEntity<TrainingBannerDTO> getActiveTrainingForUser(@PathVariable Long id,
            @RequestHeader("Accept-Language") String language) {
        try {
            TrainingBannerDTO result = trainingService.getActiveTrainingForUser(id, language);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

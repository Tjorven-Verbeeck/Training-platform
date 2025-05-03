package ap.periskal.backend.controller;

import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.service.TrainingService;

import java.security.Principal;
import java.util.List;

import ap.periskal.backend.dto.TrainingBannerAdminDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.dto.TrainingDTO;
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
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "questionImages", required = false) List<MultipartFile> questionImages)
            throws Exception {
        TrainingDTO newTraining = trainingService.createTraining(trainingDTO, imageFile, questionImages);
        return ResponseEntity.status(HttpStatus.CREATED).body(newTraining);
    }

    @GetMapping()
    public ResponseEntity<List<TrainingBannerAdminDTO>> getAllTraining() {
        List<TrainingBannerAdminDTO> result = trainingService.getAllTraining();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrainingBannerAdminDTO> getTraining(@PathVariable long id) {
        TrainingBannerAdminDTO result = trainingService.getTraining(id);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrainingDTO> updateTraining(@PathVariable Long id,
            @RequestPart("training") TrainingDTO training,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile) throws Exception {
        TrainingDTO updated = trainingService.updateTraining(id, training, imageFile);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/active")
    public ResponseEntity<List<TrainingBannerDTO>> getAllActiveTrainingForUser(
            @RequestHeader("Accept-Language") String language, Principal principal) {
        String userid = principal.getName();
        List<TrainingBannerDTO> result = trainingService.getActiveTrainingsForUser(language, userid);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/active/{id}")
    public ResponseEntity<TrainingBannerDTO> getActiveTrainingForUser(@PathVariable Long id,
            @RequestHeader("Accept-Language") String language, Principal principal) {
        String userId = principal.getName();
        TrainingBannerDTO result = trainingService.getActiveTrainingForUser(id, language, userId);
        return ResponseEntity.ok(result);
    }

}

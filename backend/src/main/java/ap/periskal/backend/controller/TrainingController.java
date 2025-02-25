package ap.periskal.backend.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.service.TrainingService;

@RestController
public class TrainingController {

    private TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    // banner
    @PostMapping("/uploadImage")
    public String uploadImage(@RequestParam MultipartFile imageFile) {
        try {
            trainingService.saveImage(imageFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "home";
    }
}

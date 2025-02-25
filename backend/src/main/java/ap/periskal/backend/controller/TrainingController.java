package ap.periskal.backend.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ap.periskal.backend.service.TrainingService;

@RestController
@RequestMapping("/training")
public class TrainingController {

    private TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    // banner

    @PostMapping("/{id}/uploadImage")
    public String uploadImage(@PathVariable Long id, @RequestParam MultipartFile imageFile) {
        try {
            trainingService.saveImage(id, imageFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "home";
    }
}

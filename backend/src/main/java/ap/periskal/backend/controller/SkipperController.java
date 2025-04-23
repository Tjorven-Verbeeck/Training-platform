package ap.periskal.backend.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.SkipperDTO; //
import ap.periskal.backend.dto.TrainingBannerDTO; //
import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;
import ap.periskal.backend.service.AuthService;
import ap.periskal.backend.service.ProgressService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/skipper")
public class SkipperController {

    private final AuthService authService;

    private final UserRepository userRepository; //
    private final TrainingRepository trainingRepository; //
    private final ProgressService progressService; //

    public SkipperController(AuthService authService, UserRepository userRepository, TrainingRepository trainingRepository, ProgressService progressService) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.trainingRepository = trainingRepository;
        this.progressService = progressService;
    }

    @GetMapping
    public ResponseEntity<List<Client>> getSkippers(HttpServletRequest request) {

        UserDTO userDTO = authService.getUserFromRequest(request);

        return ResponseEntity.ok(userDTO.getSkippers());
    }
    
    @GetMapping("/progress")
    public ResponseEntity<List<SkipperDTO>> getSkippersWithTrainingProgress(HttpServletRequest request) {
        UserDTO fleetManager = authService.getUserFromRequest(request);

        System.out.println("Fleet Manager: " + fleetManager.getUserId() + " - " + fleetManager.getUsername());

        List<Client> skippers = fleetManager.getSkippers();

        List<SkipperDTO> skippersWithProgress = new ArrayList<>();

        for (Client client : skippers) {
            Optional<User> optionalUser = userRepository.findByUserId(client.getId());

            if (optionalUser.isEmpty()) {
                skippersWithProgress.add(SkipperDTO.builder()
                    .userId(client.getId())
                    .username(client.getUsername())
                    .trainings(Collections.emptyList())
                    .build());
                continue;
            }

            User user = optionalUser.get();

            System.out.println("User found: " + user.getUserId() + " - " + user.getUsername());

            List<Training> activeTrainings = trainingRepository.findByActiveTrue();

            System.out.println("Number of active trainings: " + activeTrainings.size());

            List<TrainingBannerDTO> trainingsWithProgress = activeTrainings.stream().map(training -> {
                int progress = progressService.calculateTrainingProgress(training.getId(), user.getUserId());
                System.out.println("Calculated progress for training " + training.getId() + " (" + training.getNameEnglish() + "): " + progress + "%");
                return TrainingBannerDTO.builder()
                    .id(training.getId())
                    .name(training.getNameEnglish())
                    .description(training.getDescriptionEnglish())
                    .product(training.getProduct())
                    .bannerBase64(training.getBannerPath())
                    .active(training.getActive())
                    .progressPercentage(progress)
                    .build();
                }).toList();

            skippersWithProgress.add(SkipperDTO.builder()
                .userId(client.getId())
                .username(client.getUsername())
                .firstname(client.getFirstname()) 
                .lastname(client.getLastname())   
                .shipname(client.getShipname())  
                .products(client.getProducts())
                .trainings(trainingsWithProgress)
                .build());
        }

        return ResponseEntity.ok(skippersWithProgress);
    }

}












// package ap.periskal.backend.controller;

// import java.util.ArrayList;
// import java.util.List;
// import java.util.stream.Collectors;

// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import ap.periskal.backend.dto.TrainingBannerDTO;
// import ap.periskal.backend.dto.UserDTO;
// import ap.periskal.backend.model.Training;
// import ap.periskal.backend.model.soap.Client;
// import ap.periskal.backend.repository.UserRepository;
// import ap.periskal.backend.service.AuthService;
// import ap.periskal.backend.service.ProgressService;
// import jakarta.servlet.http.HttpServletRequest;
// import lombok.extern.slf4j.Slf4j;

// @Slf4j
// @RestController
// @RequestMapping("/skipper")
// public class SkipperController {

//     private final AuthService authService;

//     private final ProgressService progressService;

//     private final UserRepository userRepository;

//     public SkipperController(AuthService authService, ProgressService progressService, UserRepository userRepository) {
//         this.authService = authService;
//         this.progressService = progressService;
//         this.userRepository = userRepository;
//     }

//     @GetMapping
//     public ResponseEntity<List<Client>> getSkippers(HttpServletRequest request) {
//         UserDTO userDTO = authService.getUserFromRequest(request);

//         // For each skipper, calculate their progress
//         for (Client skipper : userDTO.getSkippers()) {
//             List<TrainingBannerDTO> trainingBannerList = new ArrayList<>();

//             // Get the list of trainings completed by the skipper (this can be done via the User-Training relation)
//             List<Training> completedTrainings = /* Fetch completed trainings for the user from DB */;
            
//             for (Training training : completedTrainings) {
//                 // Calculate progress for each training
//                 int trainingProgress = progressService.calculateTrainingProgress(training.getId(), userDTO.getUserId());

//                 // Create TrainingBannerDTO with progress
//                 TrainingBannerDTO trainingBanner = TrainingBannerDTO.builder()
//                         .id(training.getId())
//                         .active(training.isActive())
//                         .name(training.getName())
//                         .description(training.getDescription())
//                         .bannerBase64(training.getBannerBase64())
//                         .product(training.getProduct())
//                         .progressPercentage(trainingProgress) // Include progress percentage
//                         .build();

//                 // Add the progress to the list of training banners for this skipper
//                 trainingBannerList.add(trainingBanner);
//             }

//             // Build SkipperDTO with progress data for all trainings
//             SkipperDTO skipperDTO = SkipperDTO.builder()
//                     .skipper(skipper)
//                     .trainingBanners(trainingBannerList)
//                     .build();

//             skippersWithProgress.add(skipperDTO);
//         }

//         return ResponseEntity.ok(userDTO.getSkippers());
//     }
// }

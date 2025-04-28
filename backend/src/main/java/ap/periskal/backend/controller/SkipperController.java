package ap.periskal.backend.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ap.periskal.backend.dto.SkipperDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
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

    private final UserRepository userRepository;
    private final TrainingRepository trainingRepository;
    private final ProgressService progressService;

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

    @GetMapping("/fleetproducts")
    public ResponseEntity<List<String>> getFleetProducts(HttpServletRequest request) {
        UserDTO userDTO = authService.getUserFromRequest(request);
    
        if (!"Fleetmanager".equalsIgnoreCase(userDTO.getRole())) {
            return ResponseEntity.status(403).build();
        }

        List<String> products = new ArrayList<>();
        
        if (userDTO.getSkippers() != null) {
            for (Client skipper : userDTO.getSkippers()) {
                if (skipper.getProducts() != null) {
                    products.addAll(skipper.getProducts());
                }
            }
        }
    
        List<String> distinctProducts = products.stream()
            .distinct()
            .toList();
    
        return ResponseEntity.ok(distinctProducts);
    }
    
    @GetMapping("/progress")
    public ResponseEntity<List<SkipperDTO>> getSkippersWithTrainingProgress(HttpServletRequest request) {
        UserDTO dto = authService.getUserFromRequest(request);

        List<Client> skippers = dto.getSkippers();

        List<SkipperDTO> skippersWithProgress = new ArrayList<>();

        for (Client client : skippers) {
            Optional<User> optionalUser = userRepository.findByUserId(client.getId());

            if (optionalUser.isEmpty()) {
                skippersWithProgress.add(SkipperDTO.builder()
                    .userId(client.getId())
                    .username(client.getUsername())
                    .firstname(client.getFirstname())
                    .lastname(client.getLastname())
                    .shipname(client.getShipname())
                    .role(client.getRole())
                    .products(client.getProducts())
                    .trainings(Collections.emptyList())
                    .build());
                continue;
            }

            User user = optionalUser.get();

            List<Training> activeTrainings = trainingRepository.findByActiveTrue();

            List<TrainingBannerDTO> trainingsWithProgress = activeTrainings.stream().map(training -> {
                int progress = progressService.calculateTrainingProgress(training.getId(), user.getUserId());
                return Map.entry(training, progress);
            })
            .filter(entry -> entry.getValue() > 0)
            .map(entry -> {
                Training training = entry.getKey();
                int progress = entry.getValue();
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
            
            if (trainingsWithProgress.isEmpty()) {
                trainingsWithProgress = new ArrayList<>();
            }

            skippersWithProgress.add(SkipperDTO.builder()
                .userId(client.getId())
                .username(client.getUsername())
                .firstname(client.getFirstname()) 
                .lastname(client.getLastname())   
                .shipname(client.getShipname())  
                .products(client.getProducts())
                .role(client.getRole())
                .trainings(trainingsWithProgress)
                .build());
        }

        return ResponseEntity.ok(skippersWithProgress);
    }

}

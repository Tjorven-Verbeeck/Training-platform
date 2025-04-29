package ap.periskal.backend.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.SkipperDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;

@Service
public class SkipperService {

    private final UserRepository userRepository;
    private final TrainingRepository trainingRepository;
    private final ProgressService progressService;

    public SkipperService(UserRepository userRepository, TrainingRepository trainingRepository, ProgressService progressService) {
        this.userRepository = userRepository;
        this.trainingRepository = trainingRepository;
        this.progressService = progressService;
    }

    public List<String> getDistinctProducts(List<Client> skippers) {
        return skippers.stream()
            .flatMap(skipper -> Optional.ofNullable(skipper.getProducts()).orElse(Collections.emptyList()).stream())
            .distinct()
            .toList();
    }

    public List<SkipperDTO> getSkippersWithProgress(List<Client> skippers) {
        List<Training> activeTrainings = trainingRepository.findByActiveTrue();

        return skippers.stream().map(client -> {
            Optional<User> optionalUser;
            optionalUser = userRepository.findByUserId(client.getId());

            List<TrainingBannerDTO> trainings;
            trainings = optionalUser.map(user ->
                    {
                return activeTrainings.stream()
                        .map(training -> Map.entry(training, progressService.calculateTrainingProgress(training.getId(), user.getUserId())))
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
            }
            ).orElse(Collections.emptyList());

            return SkipperDTO.builder()
                .userId(client.getId())
                .username(client.getUsername())
                .firstname(client.getFirstname())
                .lastname(client.getLastname())
                .shipname(client.getShipname())
                .products(client.getProducts())
                .role(client.getRole())
                .trainings(trainings)
                .build();
        }).toList();
    }
}

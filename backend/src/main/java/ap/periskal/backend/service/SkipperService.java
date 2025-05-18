package ap.periskal.backend.service;

import java.util.Base64;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.AssignSkipperRequestDTO;
import ap.periskal.backend.dto.AssignTrainingRequestDTO;
import ap.periskal.backend.dto.SkipperDTO;
import ap.periskal.backend.dto.TrainingBannerDTO;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.notfound.UserNotFoundException;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.TrainingAssignment;
import ap.periskal.backend.model.User;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.repository.TrainingAssignmentRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SkipperService {

    private final UserRepository userRepository;
    private final TrainingRepository trainingRepository;
    private final ProgressService progressService;
    private final TrainingAssignmentRepository trainingAssignmentRepository;

    public SkipperService(UserRepository userRepository, TrainingRepository trainingRepository,
            ProgressService progressService, TrainingAssignmentRepository trainingAssignmentRepository) {
        this.userRepository = userRepository;
        this.trainingRepository = trainingRepository;
        this.progressService = progressService;
        this.trainingAssignmentRepository = trainingAssignmentRepository;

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
            trainings = optionalUser.map(user -> {
                return activeTrainings.stream()
                        .map(training -> Map.entry(training,
                                progressService.calculateTrainingProgress(training.getId(), user.getUserId())))
                        .filter(entry -> entry.getValue() > 0)
                        .map(entry -> {
                            Training training = entry.getKey();
                            int progress = entry.getValue();
                            String bannerBase64 = null;
                            if (training.getBannerImage() != null) {
                                bannerBase64 = "data:image;base64," +
                                        Base64.getEncoder().encodeToString(training.getBannerImage());
                            }
                            return TrainingBannerDTO.builder()
                                    .id(training.getId())
                                    .name(training.getNameEnglish())
                                    .description(training.getDescriptionEnglish())
                                    .product(training.getProduct())
                                    .bannerBase64(bannerBase64)
                                    .active(training.getActive())
                                    .progressPercentage(progress)
                                    .build();
                        }).toList();
            }).orElse(Collections.emptyList());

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

    public void AssignTrainingWithSkipperIds(AssignSkipperRequestDTO request) {
        if (request.getTrainingId() == null) {
            throw new TrainingNotFoundException("Training is not found");
        }

        request.getUserIds().forEach(
                p -> {
                    TrainingAssignment trainingAssignment = new TrainingAssignment();
                    trainingAssignment.setSkipperId(p);
                    trainingAssignment.setTrainingId(request.getTrainingId());
                    trainingAssignment.setDate(LocalDateTime.now());
                    trainingAssignmentRepository.save(trainingAssignment);
                });
    }

    public void AssignTrainingWithTrainingIds(AssignTrainingRequestDTO request) {
        if (request.getUserId() == null || request.getUserId() == "") {
            throw new UserNotFoundException("User is not found");
        }

        request.getTrainingIds().forEach(
                p -> {
                    TrainingAssignment trainingAssignment = new TrainingAssignment();
                    trainingAssignment.setSkipperId(request.getUserId());
                    trainingAssignment.setTrainingId(p);
                    trainingAssignment.setDate(LocalDateTime.now());
                    trainingAssignmentRepository.save(trainingAssignment);
                });
    }

    public List<TrainingAssignment> GetAllAssignmentsForUser(String userId) {
        return trainingAssignmentRepository.findBySkipperId(userId);
    }

    public List<TrainingAssignment> GetAllUsersForTraining(Long trainingId) {
        return trainingAssignmentRepository.findByTrainingId(trainingId);
    }

}

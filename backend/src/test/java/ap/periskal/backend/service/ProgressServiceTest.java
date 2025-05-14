package ap.periskal.backend.service;

import ap.periskal.backend.model.*;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.*;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional
public class ProgressServiceTest {

    private final ProgressService progressService;
    private final UserRepository userRepository;
    private final ModuleRepository moduleRepository;
    private final TrainingRepository trainingRepository;
    private final ComponentRepository componentRepository;
    private final ProgressRepository progressRepository;

    public ProgressServiceTest(
            ProgressService progressService,
            UserRepository userRepository,
            ModuleRepository moduleRepository,
            TrainingRepository trainingRepository,
            ComponentRepository componentRepository,
            ProgressRepository progressRepository) {
        this.progressService = progressService;
        this.userRepository = userRepository;
        this.moduleRepository = moduleRepository;
        this.trainingRepository = trainingRepository;
        this.componentRepository = componentRepository;
        this.progressRepository = progressRepository;
    }

    private User user;
    private Training training;
    private Module module;
    private Component component1;
    private Component component2;

    @BeforeEach
    void setUp() {
        progressRepository.deleteAll();
        componentRepository.deleteAll();
        moduleRepository.deleteAll();
        trainingRepository.deleteAll();
        userRepository.deleteAll();

        user = new User();
        user.setUserId("user123");
        user = userRepository.save(user);

        training = Training.builder()
                .nameEnglish("Training")
                .descriptionEnglish("Description")
                .build();
        training = trainingRepository.save(training);

        module = Module.builder()
                .nameEnglish("Module 1")
                .descriptionEnglish("Description 1")
                .training(training)
                .active(true)
                .build();
        module = moduleRepository.save(module);

        component1 = Component.builder()
                .textEnglish("Component 1")
                .module(module)
                .active(true)
                .build();
        component2 = Component.builder()
                .textEnglish("Component 2")
                .module(module)
                .active(true)
                .build();
        componentRepository.saveAll(List.of(component1, component2));
    }

    @Test
    void updateProgress_shouldSaveCompletionStatus() {
        Progress progress = progressService.updateProgress(user.getUserId(), component1.getId(), true);

        assertThat(progress).isNotNull();
        assertThat(progress.isCompleted()).isTrue();
        assertThat(progress.getComponent().getId()).isEqualTo(component1.getId());
        assertThat(progress.getUser().getUserId()).isEqualTo(user.getUserId());
    }

    @Test
    void calculateModuleProgress_shouldReturnCorrectPercentage() {
        progressService.updateProgress(user.getUserId(), component1.getId(), true);

        int progressPercent = progressService.calculateModuleProgress(module.getId(), user.getUserId());

        assertThat(progressPercent).isEqualTo(50);
    }

    @Test
    void calculateModuleProgress_shouldReturn0() {
        progressService.updateProgress(user.getUserId(), component1.getId(), true);

        int progressPercent = progressService.calculateModuleProgress(0L, user.getUserId());

        assertThat(progressPercent).isEqualTo(0);
    }

    @Test
    void calculateTrainingProgress_shouldReturnCorrectPercentage() {
        progressService.updateProgress(user.getUserId(), component1.getId(), true);
        progressService.updateProgress(user.getUserId(), component2.getId(), true);

        int progressPercent = progressService.calculateTrainingProgress(training.getId(), user.getUserId());

        assertThat(progressPercent).isEqualTo(100);
    }

    @Test
    void calculateModuleProgress_shouldReturnZeroIfUserHasNoProgress() {

        int progressPercent = progressService.calculateModuleProgress(module.getId(), user.getUserId());

        assertThat(progressPercent).isEqualTo(0);
    }

    @Test
    void calculateTrainingProgress_shouldReturnZeroIfUserHasNoProgress() {

        int progressPercent = progressService.calculateTrainingProgress(training.getId(), user.getUserId());

        assertThat(progressPercent).isEqualTo(0);
    }

    @Test
    void getLatestProgressTimeForModule_shouldReturnLatestTimestamp() {

        progressService.updateProgress(user.getUserId(), component1.getId(), true);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        progressService.updateProgress(user.getUserId(), component2.getId(), true);

        var latest = progressService.getLatestProgressTimeForModule(module.getId(), user.getUserId());

        assertThat(latest).isNotNull();
        assertThat(latest).isEqualTo(
                progressRepository.findByUserAndComponentIn(user, List.of(component1, component2))
                        .stream()
                        .map(Progress::getCompletedAt)
                        .filter(t -> t != null)
                        .max(LocalDateTime::compareTo)
                        .orElse(null));
    }

    @Test
    void getLatestProgressTimeForTraining_shouldReturnLatestTimestamp() {

        progressService.updateProgress(user.getUserId(), component1.getId(), true);
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        progressService.updateProgress(user.getUserId(), component2.getId(), true);

        var latest = progressService.getLatestProgressTimeForTraining(training.getId(), user.getUserId());

        assertThat(latest).isNotNull();
        assertThat(latest).isEqualTo(
                progressRepository.findByUserAndComponentIn(user, List.of(component1, component2))
                        .stream()
                        .map(Progress::getCompletedAt)
                        .filter(t -> t != null)
                        .max(LocalDateTime::compareTo)
                        .orElse(null));
    }

}

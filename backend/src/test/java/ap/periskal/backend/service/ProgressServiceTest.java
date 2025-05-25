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
class ProgressServiceTest {

    private final ProgressService progressService;
    private final UserRepository userRepository;
    private final ModuleRepository moduleRepository;
    private final TrainingRepository trainingRepository;
    private final ComponentRepository componentRepository;
    private final ProgressRepository progressRepository;

    ProgressServiceTest(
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
    private Module module1;
    private Module module2;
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

        module1 = Module.builder()
                .nameEnglish("Module 1")
                .descriptionEnglish("Description 1")
                .training(training)
                .active(true)
                .build();
        module1 = moduleRepository.save(module1);
        module2 = Module.builder()
                .nameEnglish("Module 2")
                .descriptionEnglish("Description 2")
                .training(training)
                .active(true)
                .build();
        module2 = moduleRepository.save(module2);

        component1 = Component.builder()
                .textEnglish("Component 1")
                .module(module1)
                .active(true)
                .build();
        component2 = Component.builder()
                .textEnglish("Component 2")
                .module(module1)
                .active(true)
                .build();
        componentRepository.saveAll(List.of(component1, component2));
    }

    @Test
    void updateProgress_shouldSaveCompletionStatus() {
        Progress progress = progressService.updateProgress(user.getUserId(), module1.getId(), true);

        assertThat(progress).isNotNull();
        assertThat(progress.isCompleted()).isTrue();
        assertThat(progress.getModule().getId()).isEqualTo(module1.getId());
        assertThat(progress.getUser().getUserId()).isEqualTo(user.getUserId());
    }

    @Test
    void calculateModuleProgress_shouldReturnCorrectPercentage() {
        progressService.updateProgress(user.getUserId(), module1.getId(), true);

        boolean progress = progressService.checkModuleProgress(module1, user.getUserId());

        assertThat(progress).isTrue();
    }

    @Test
    void calculateModuleProgress_shouldReturn0() {
        progressService.updateProgress(user.getUserId(), module1.getId(), false);

        boolean progress = progressService.checkModuleProgress(module1, user.getUserId());

        assertThat(progress).isFalse();
    }

    @Test
    void calculateTrainingProgress_shouldReturnCorrectPercentage() {
        progressService.updateProgress(user.getUserId(), module1.getId(), true);
        progressService.updateProgress(user.getUserId(), module2.getId(), true);

        int progressPercent = progressService.calculateTrainingProgress(training.getId(), user.getUserId());

        assertThat(progressPercent).isEqualTo(100);
    }

    @Test
    void calculateModuleProgress_shouldReturnZeroIfUserHasNoProgress() {

        boolean progressPercent = progressService.checkModuleProgress(module1, user.getUserId());

        assertThat(progressPercent).isFalse();
    }

    @Test
    void calculateTrainingProgress_shouldReturnZeroIfUserHasNoProgress() {

        int progressPercent = progressService.calculateTrainingProgress(training.getId(), user.getUserId());

        assertThat(progressPercent).isZero();
    }

    @Test
    void getLatestProgressTimeForModule_shouldReturnLatestTimestamp() {

        progressService.updateProgress(user.getUserId(), module1.getId(), true);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        progressService.updateProgress(user.getUserId(), module2.getId(), true);

        var latest = progressService.getLatestProgressTimeForModule(module1.getId(), user.getUserId());

        assertThat(latest).isNotNull();
        assertThat(latest).isEqualTo(
                progressRepository.findByUserAndModule(user, module1)
                        .stream()
                        .map(Progress::getCompletedAt)
                        .filter(t -> t != null)
                        .max(LocalDateTime::compareTo)
                        .orElse(null));
    }

    @Test
    void getLatestProgressTimeForTraining_shouldReturnLatestTimestamp() {

        progressService.updateProgress(user.getUserId(), module1.getId(), true);
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        progressService.updateProgress(user.getUserId(), module2.getId(), true);

        var latest = progressService.getLatestProgressTimeForTraining(training.getId(), user.getUserId());

        assertThat(latest).isNotNull();
        assertThat(latest).isEqualTo(
                progressRepository.findByUserAndModuleIn(user, List.of(module1, module2))
                        .stream()
                        .map(Progress::getCompletedAt)
                        .filter(t -> t != null)
                        .max(LocalDateTime::compareTo)
                        .orElse(null));
    }

}

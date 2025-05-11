package ap.periskal.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ap.periskal.backend.dto.ExamDTO;
import ap.periskal.backend.model.Exam;
import ap.periskal.backend.model.Question;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.ExamRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;

class ExamServiceTest {

    private ExamRepository examRepository;
    private TrainingRepository trainingRepository;
    private UserRepository userRepository;
    private ExamService examService;

    @BeforeEach
    void setUp() {
        examRepository = mock(ExamRepository.class);
        trainingRepository = mock(TrainingRepository.class);
        userRepository = mock(UserRepository.class);
        examService = new ExamService(examRepository, trainingRepository, userRepository);
    }

    @Test
    void generateExam_returnsExamDTO_withEmptyQuestions_whenTrainingHasNoModules() {
        Long trainingId = 1L;
        String userId = "user1";

        Training training = new Training();
        training.setId(trainingId);
        training.setExamDuration(60L);
        training.setMinimumExamScore(80L);
        training.setModules(new ArrayList<>());

        User user = new User();
        user.setId(1L);
        user.setUserId(userId);

        when(trainingRepository.findById(trainingId)).thenReturn(Optional.of(training));
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(user));

        Exam savedExam = new Exam();
        savedExam.setId(1L);
        savedExam.setTraining(training);
        savedExam.setUser(user);
        savedExam.setQuestions(new ArrayList<>());
        savedExam.setExamDuration(training.getExamDuration());
        savedExam.setMinimumScore(training.getMinimumExamScore());
        savedExam.setGeneratedAt(LocalDateTime.now());

        when(examRepository.save(any(Exam.class))).thenReturn(savedExam);

        ExamDTO result = examService.generateExam(trainingId, userId);

        assertNotNull(result);
        assertTrue(result.getQuestions().isEmpty());
    }

    @Test
    void generateExam_throwsException_whenUserIdIsEmpty() {
        Long trainingId = 1L;
        String userId = "";

        assertThrows(RuntimeException.class, () -> {
            examService.generateExam(trainingId, userId);
        });
    }

    @Test
    void generateExam_throwsException_whenTrainingIdIsNull() {
        Long trainingId = null;
        String userId = "user1";

        assertThrows(RuntimeException.class, () -> {
            examService.generateExam(trainingId, userId);
        });
    }
}

package ap.periskal.backend.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ap.periskal.backend.dto.ExamDTO;
import ap.periskal.backend.dto.ExamResultDTO;
import ap.periskal.backend.dto.ExamResultDetailsDTO;
import ap.periskal.backend.dto.SubmittedExamDTO;
import ap.periskal.backend.model.Exam;
import ap.periskal.backend.model.ExamResult;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Option;
import ap.periskal.backend.model.Question;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.ExamRepository;
import ap.periskal.backend.repository.ExamResultRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;

class ExamServiceTest {

    private ExamRepository examRepository;
    private TrainingRepository trainingRepository;
    private UserRepository userRepository;
    private ExamService examService;
    private ExamResultRepository examResultRepository;

    @BeforeEach
    void setUp() {
        examRepository = mock(ExamRepository.class);
        trainingRepository = mock(TrainingRepository.class);
        userRepository = mock(UserRepository.class);
        examResultRepository = mock(ExamResultRepository.class);
        examService = new ExamService(examRepository, trainingRepository, userRepository, examResultRepository);
    }

    // region tests

    @Test
    void givenTrainingWithNoModules_whenGenerateExam_thenReturnExamWithEmptyQuestions() {
        Long trainingId = 1L;
        String userId = "user1";

        Training training = new Training();
        training.setId(trainingId);
        training.setExamDuration(60L);
        training.setMinimumExamScore(80L);
        training.setModules(new ArrayList<>());

        User user = new User();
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
    void givenEmptyUserId_whenGenerateExam_thenThrowRuntimeException() {
        Long trainingId = 1L;
        String userId = "";

        assertThrows(RuntimeException.class, () -> {
            examService.generateExam(trainingId, userId);
        });
    }

    @Test
    void givenNullTrainingId_whenGenerateExam_thenThrowRuntimeException() {
        Long trainingId = null;
        String userId = "user1";

        assertThrows(RuntimeException.class, () -> {
            examService.generateExam(trainingId, userId);
        });
    }

    @Test
    void givenTrainingWithMultipleModules_whenGenerateExam_thenCombineModuleQuestions() {
        Long trainingId = 1L;
        String userId = "user1";

        Module module1 = new Module();
        module1.setQuestionAmount(3L);
        module1.setQuestions(IntStream.rangeClosed(1, 5)
                .mapToObj(i -> {
                    Question q = new Question();
                    q.setId((long) i);
                    q.setTextEnglish("Module1-Q" + i);
                    return q;
                }).collect(Collectors.toList()));

        Module module2 = new Module();
        module2.setQuestionAmount(2L);
        module2.setQuestions(IntStream.rangeClosed(6, 8)
                .mapToObj(i -> {
                    Question q = new Question();
                    q.setId((long) i);
                    q.setTextEnglish("Module2-Q" + i);
                    return q;
                }).collect(Collectors.toList()));

        Training training = new Training();
        training.setId(trainingId);
        training.setModules(List.of(module1, module2));

        User user = new User();
        user.setUserId(userId);

        when(trainingRepository.findById(trainingId)).thenReturn(Optional.of(training));
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(user));
        when(examRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ExamDTO result = examService.generateExam(trainingId, userId);

        assertEquals(5, result.getQuestions().size());
        verify(examRepository).save(any(Exam.class));
    }

    @Test
    void givenPartiallyCorrectAnswers_whenEvaluateExam_thenReturnPartialScore() {
        Exam exam = new Exam();
        exam.setId(1L);
        exam.setMinimumScore(50L);

        Question q1 = new Question();
        q1.setId(1L);
        q1.setOptions(List.of(
                createOption(1L, true),
                createOption(2L, false)));

        Question q2 = new Question();
        q2.setId(2L);
        q2.setOptions(List.of(
                createOption(3L, false),
                createOption(4L, true)));

        exam.setQuestions(List.of(q1, q2));

        SubmittedExamDTO submission = SubmittedExamDTO.builder()
                .examId(1L)
                .answers(Map.of(
                        1L, List.of(1L),
                        2L, List.of(3L)))
                .build();

        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));
        when(examResultRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ExamResultDTO result = examService.evaluateAndSaveResult(submission);

        assertEquals(1, result.getScore());
        assertEquals(2, result.getMaxScore());
        assertTrue(result.isPassed());
    }

    // endregion

    @Test
    void givenValidUserId_whenGetResultsForUser_thenReturnExamResultDetails() {
        String userId = "user123";
        Exam exam = new Exam();
        exam.setId(1L);
    
        Training training = new Training();
        training.setNameEnglish("Safety Training");
        training.setNameDutch("Veiligheidstraining");
        training.setNameFrench("Formation sécurité");
        training.setNameGerman("Sicherheitstraining");
        exam.setTraining(training);

        ExamResult examResult = new ExamResult();
        examResult.setSubmittedAt(LocalDateTime.now());
        examResult.setScore(80);
        examResult.setMaxScore(100);
        examResult.setPassed(true);
        examResult.setExam(exam);

        when(examResultRepository.findByUser_UserId(userId)).thenReturn(List.of(examResult));

        List<ExamResultDetailsDTO> results = examService.getResultsForUser(userId);

        assertNotNull(results);
        assertEquals(1, results.size());
    
        ExamResultDetailsDTO dto = results.get(0);
        assertEquals(examResult.getSubmittedAt(), dto.getSubmittedAt());
        assertEquals(examResult.getScore(), dto.getScore());
        assertEquals(examResult.getMaxScore(), dto.getMaxScore());
        assertEquals(examResult.isPassed(), dto.isPassed());
        assertEquals(exam.getId(), dto.getExamId());
        assertEquals(training.getNameEnglish(), dto.getTrainingNameEnglish());
        assertEquals(training.getNameDutch(), dto.getTrainingNameDutch());
        assertEquals(training.getNameFrench(), dto.getTrainingNameFrench());
        assertEquals(training.getNameGerman(), dto.getTrainingNameGerman());

        verify(examResultRepository).findByUser_UserId(userId);
    }

    // region Helpermethods

    private Option createOption(Long id, boolean isCorrect) {
        Option option = new Option();
        option.setId(id);
        option.setIsCorrect(isCorrect);
        return option;
    }

    // endregion
}

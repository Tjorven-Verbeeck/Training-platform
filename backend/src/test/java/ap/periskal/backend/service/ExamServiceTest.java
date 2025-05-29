package ap.periskal.backend.service;

import ap.periskal.backend.dto.*;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.notfound.UserNotFoundException;
import ap.periskal.backend.exception.validation.exam.NoAttemptsLeftException;
import ap.periskal.backend.model.*;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ExamServiceTest {

    private ExamRepository examRepository;
    private TrainingRepository trainingRepository;
    private UserRepository userRepository;
    private ExamResultRepository examResultRepository;
    private ExamRequestRepository examRequestRepository;
    private TrainingAssignmentRepository trainingAssignmentRepository;
    private FleetExamRequestRepository fleetExamRequestRepository;
    private FleetExamRequestDetailRepository fleetExamRequestDetailRepository;
    private JavaMailSender mailSender;
    private ExamService examService;

    @BeforeEach
    void setUp() {
        examRepository = mock(ExamRepository.class);
        trainingRepository = mock(TrainingRepository.class);
        userRepository = mock(UserRepository.class);
        examResultRepository = mock(ExamResultRepository.class);
        examRequestRepository = mock(ExamRequestRepository.class);
        trainingAssignmentRepository = mock(TrainingAssignmentRepository.class);
        fleetExamRequestRepository = mock(FleetExamRequestRepository.class);
        fleetExamRequestDetailRepository = mock(FleetExamRequestDetailRepository.class);
        mailSender = mock(JavaMailSender.class);
        examService = new ExamService(
            examRepository, trainingRepository, userRepository,
            examResultRepository, examRequestRepository, trainingAssignmentRepository,
            fleetExamRequestRepository, fleetExamRequestDetailRepository, mailSender
        );
    }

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

        TrainingAssignment assignment = new TrainingAssignment();
        assignment.setId(1L);
        assignment.setTrainingId(trainingId);
        assignment.setSkipperId(userId);
        assignment.setAttemptsRemaining(2);
        assignment.setDate(LocalDateTime.now());

        when(trainingRepository.findById(trainingId)).thenReturn(Optional.of(training));
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(user));
        when(trainingAssignmentRepository.findBySkipperIdAndTrainingIdAndAttemptsRemainingGreaterThan(userId, trainingId, 0))
                .thenReturn(List.of(assignment));

        Exam savedExam = new Exam();
        savedExam.setId(1L);
        savedExam.setTraining(training);
        savedExam.setUser(user);
        savedExam.setAssignment(assignment);
        savedExam.setQuestions(new ArrayList<>());
        savedExam.setExamDuration(training.getExamDuration());
        savedExam.setMinimumScore(training.getMinimumExamScore());
        savedExam.setGeneratedAt(LocalDateTime.now());

        when(examRepository.save(any(Exam.class))).thenReturn(savedExam);

        ExamDTO result = examService.generateExam(trainingId, userId);

        assertNotNull(result);
        assertTrue(result.getQuestions().isEmpty());

        verify(trainingAssignmentRepository).save(argThat(a ->
                a.getId().equals(assignment.getId()) && a.getAttemptsRemaining() == 1
        ));
    }

    @Test
    void givenNoRemainingAttempts_whenGenerateExam_thenThrowNoAttemptsLeftException() {
        Long trainingId = 1L;
        String userId = "user1";

        when(trainingRepository.findById(trainingId)).thenReturn(Optional.of(new Training()));
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(new User()));
        when(trainingAssignmentRepository.findBySkipperIdAndTrainingIdAndAttemptsRemainingGreaterThan(userId, trainingId, 0))
                .thenReturn(List.of());

        assertThrows(NoAttemptsLeftException.class, () -> examService.generateExam(trainingId, userId));
    }

    @Test
    void givenEmptyUserId_whenGenerateExam_thenThrowRuntimeException() {
        assertThrows(RuntimeException.class, () -> examService.generateExam(1L, ""));
    }

    @Test
    void givenNullTrainingId_whenGenerateExam_thenThrowRuntimeException() {
        assertThrows(RuntimeException.class, () -> examService.generateExam(null, "user1"));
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
                }).toList());

        Module module2 = new Module();
        module2.setQuestionAmount(2L);
        module2.setQuestions(IntStream.rangeClosed(6, 8)
                .mapToObj(i -> {
                    Question q = new Question();
                    q.setId((long) i);
                    q.setTextEnglish("Module2-Q" + i);
                    return q;
                }).toList());

        Training training = new Training();
        training.setId(trainingId);
        training.setModules(List.of(module1, module2));

        User user = new User();
        user.setUserId(userId);

        TrainingAssignment assignment = new TrainingAssignment();
        assignment.setId(1L);
        assignment.setTrainingId(trainingId);
        assignment.setSkipperId(userId);
        assignment.setAttemptsRemaining(2);

        when(trainingRepository.findById(trainingId)).thenReturn(Optional.of(training));
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(user));
        when(trainingAssignmentRepository.findBySkipperIdAndTrainingIdAndAttemptsRemainingGreaterThan(userId, trainingId, 0))
                .thenReturn(List.of(assignment));
        when(examRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ExamDTO result = examService.generateExam(trainingId, userId);

        assertEquals(5, result.getQuestions().size());
        verify(examRepository).save(argThat(exam -> exam.getAssignment().equals(assignment)));
        verify(trainingAssignmentRepository).save(argThat(a -> a.getAttemptsRemaining() == 1));
    }

    @Test
    void givenModuleWithNullQuestionAmount_whenGenerateExam_thenNoQuestionsFromModule() {
        Long trainingId = 1L;
        String userId = "user1";

        Module module = new Module();
        module.setQuestionAmount(null);
        module.setQuestions(IntStream.rangeClosed(1, 3)
                .mapToObj(i -> {
                    Question q = new Question();
                    q.setId((long) i);
                    q.setTextEnglish("Question" + i);
                    return q;
                }).toList());

        Training training = new Training();
        training.setId(trainingId);
        training.setExamDuration(60L);
        training.setMinimumExamScore(80L);
        training.setModules(List.of(module));

        User user = new User();
        user.setUserId(userId);

        TrainingAssignment assignment = new TrainingAssignment();
        assignment.setId(1L);
        assignment.setTrainingId(trainingId);
        assignment.setSkipperId(userId);
        assignment.setAttemptsRemaining(2);

        when(trainingRepository.findById(trainingId)).thenReturn(Optional.of(training));
        when(userRepository.findByUserId(userId)).thenReturn(Optional.of(user));
        when(trainingAssignmentRepository.findBySkipperIdAndTrainingIdAndAttemptsRemainingGreaterThan(userId, trainingId, 0))
                .thenReturn(List.of(assignment));
        when(examRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ExamDTO result = examService.generateExam(trainingId, userId);

        assertNotNull(result);
        assertTrue(result.getQuestions().isEmpty());
        verify(examRepository).save(argThat(exam -> exam.getAssignment().equals(assignment)));
        verify(trainingAssignmentRepository).save(argThat(a -> a.getAttemptsRemaining() == 1));
    }

    @Test
    void givenPartiallyCorrectAnswers_whenEvaluateExam_thenReturnPartialScore() {
        Exam exam = new Exam();
        exam.setId(1L);
        exam.setMinimumScore(50L);
        exam.setGeneratedAt(LocalDateTime.now().minusMinutes(10));
        exam.setExamDuration(60L);

        Question q1 = new Question();
        q1.setId(1L);
        q1.setOptions(List.of(createOption(1L, true), createOption(2L, false)));

        Question q2 = new Question();
        q2.setId(2L);
        q2.setOptions(List.of(createOption(3L, false), createOption(4L, true)));

        exam.setQuestions(List.of(q1, q2));

        SubmittedExamDTO submission = SubmittedExamDTO.builder()
                .examId(1L)
                .answers(Map.of(1L, List.of(1L), 2L, List.of(3L)))
                .build();

        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));
        when(examResultRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ExamResultDTO result = examService.evaluateAndSaveResult(submission);

        assertEquals(1, result.getScore());
        assertEquals(2, result.getMaxScore());
        assertTrue(result.isPassed());
    }

    @Test
    void givenAllCorrectAnswers_whenEvaluateExam_thenReturnFullScore() {
        Exam exam = new Exam();
        exam.setId(1L);
        exam.setMinimumScore(80L);
        exam.setGeneratedAt(LocalDateTime.now().minusMinutes(10));
        exam.setExamDuration(60L);

        Question q1 = new Question();
        q1.setId(1L);
        q1.setOptions(List.of(createOption(1L, true), createOption(2L, false)));

        Question q2 = new Question();
        q2.setId(2L);
        q2.setOptions(List.of(createOption(3L, false), createOption(4L, true)));

        exam.setQuestions(List.of(q1, q2));

        SubmittedExamDTO submission = SubmittedExamDTO.builder()
                .examId(1L)
                .answers(Map.of(1L, List.of(1L), 2L, List.of(4L)))
                .build();

        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));
        when(examResultRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ExamResultDTO result = examService.evaluateAndSaveResult(submission);

        assertEquals(2, result.getScore());
        assertEquals(2, result.getMaxScore());
        assertTrue(result.isPassed());
    }

    @Test
    void givenAllIncorrectAnswers_whenEvaluateExam_thenReturnZeroScore() {
        Exam exam = new Exam();
        exam.setId(1L);
        exam.setMinimumScore(80L);
        exam.setGeneratedAt(LocalDateTime.now().minusMinutes(10));
        exam.setExamDuration(60L);

        Question q1 = new Question();
        q1.setId(1L);
        q1.setOptions(List.of(createOption(1L, true), createOption(2L, false)));

        Question q2 = new Question();
        q2.setId(2L);
        q2.setOptions(List.of(createOption(3L, false), createOption(4L, true)));

        exam.setQuestions(List.of(q1, q2));

        SubmittedExamDTO submission = SubmittedExamDTO.builder()
                .examId(1L)
                .answers(Map.of(1L, List.of(2L), 2L, List.of(3L)))
                .build();

        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));
        when(examResultRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ExamResultDTO result = examService.evaluateAndSaveResult(submission);

        assertEquals(0, result.getScore());
        assertEquals(2, result.getMaxScore());
        assertFalse(result.isPassed());
    }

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
    }

    @Test
    void givenUserIdWithNoResults_whenGetResultsForUser_thenReturnEmptyList() {
        String userId = "user999";
        when(examResultRepository.findByUser_UserId(userId)).thenReturn(List.of());

        List<ExamResultDetailsDTO> results = examService.getResultsForUser(userId);

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    void givenUserIdWithMultipleResults_whenGetResultsForUser_thenReturnAllResults() {
        String userId = "user123";
        Exam exam1 = new Exam();
        exam1.setId(1L);
        Training training1 = new Training();
        training1.setNameEnglish("Training 1");
        training1.setNameDutch("Training 1 NL");
        training1.setNameFrench("Training 1 FR");
        training1.setNameGerman("Training 1 DE");
        exam1.setTraining(training1);
        ExamResult result1 = new ExamResult();
        result1.setSubmittedAt(LocalDateTime.of(2025, 5, 20, 10, 0));
        result1.setScore(80);
        result1.setMaxScore(100);
        result1.setPassed(true);
        result1.setExam(exam1);

        Exam exam2 = new Exam();
        exam2.setId(2L);
        Training training2 = new Training();
        training2.setNameEnglish("Training 2");
        training2.setNameDutch("Training 2 NL");
        training2.setNameFrench("Training 2 FR");
        training2.setNameGerman("Training 2 DE");
        exam2.setTraining(training2);
        ExamResult result2 = new ExamResult();
        result2.setSubmittedAt(LocalDateTime.of(2025, 5, 21, 10, 0));
        result2.setScore(90);
        result2.setMaxScore(100);
        result2.setPassed(true);
        result2.setExam(exam2);

        when(examResultRepository.findByUser_UserId(userId)).thenReturn(List.of(result1, result2));

        List<ExamResultDetailsDTO> results = examService.getResultsForUser(userId);

        assertNotNull(results);
        assertEquals(2, results.size());

        ExamResultDetailsDTO dto1 = results.get(0);
        assertEquals(result1.getSubmittedAt(), dto1.getSubmittedAt());
        assertEquals(result1.getScore(), dto1.getScore());
        assertEquals(result1.getMaxScore(), dto1.getMaxScore());
        assertEquals(result1.isPassed(), dto1.isPassed());
        assertEquals(exam1.getId(), dto1.getExamId());
        assertEquals(training1.getNameEnglish(), dto1.getTrainingNameEnglish());

        ExamResultDetailsDTO dto2 = results.get(1);
        assertEquals(result2.getSubmittedAt(), dto2.getSubmittedAt());
        assertEquals(result2.getScore(), dto2.getScore());
        assertEquals(result2.getMaxScore(), dto2.getMaxScore());
        assertEquals(result2.isPassed(), dto2.isPassed());
        assertEquals(exam2.getId(), dto2.getExamId());
        assertEquals(training2.getNameEnglish(), dto2.getTrainingNameEnglish());
    }

    @Test
    void givenValidUserId_whenGetResultsForUserWithMultipleRequests_thenReturnAllResults() {
        String userId = "user123";
        Exam exam = new Exam();
        exam.setId(1L);

        Training training = new Training();
        training.setNameEnglish("Safety Training");
        training.setNameDutch("Veiligheidstraining");
        training.setNameFrench("Formation sécurité");
        training.setNameGerman("Sicherheitstraining");
        exam.setTraining(training);

        ExamResult examResult1 = new ExamResult();
        examResult1.setSubmittedAt(LocalDateTime.now().minusDays(1));
        examResult1.setScore(70);
        examResult1.setMaxScore(100);
        examResult1.setPassed(false);
        examResult1.setExam(exam);

        ExamResult examResult2 = new ExamResult();
        examResult2.setSubmittedAt(LocalDateTime.now());
        examResult2.setScore(85);
        examResult2.setMaxScore(100);
        examResult2.setPassed(true);
        examResult2.setExam(exam);

        when(examResultRepository.findByUser_UserId(userId)).thenReturn(List.of(examResult1, examResult2));

        List<ExamResultDetailsDTO> results = examService.getResultsForUser(userId);

        assertNotNull(results);
        assertEquals(2, results.size());

        ExamResultDetailsDTO dto1 = results.get(0);
        assertEquals(examResult1.getSubmittedAt(), dto1.getSubmittedAt());
        assertEquals(examResult1.getScore(), dto1.getScore());
        assertEquals(examResult1.getMaxScore(), dto1.getMaxScore());
        assertEquals(examResult1.isPassed(), dto1.isPassed());
        assertEquals(exam.getId(), dto1.getExamId());
        assertEquals(training.getNameEnglish(), dto1.getTrainingNameEnglish());

        ExamResultDetailsDTO dto2 = results.get(1);
        assertEquals(examResult2.getSubmittedAt(), dto2.getSubmittedAt());
        assertEquals(examResult2.getScore(), dto2.getScore());
        assertEquals(examResult2.getMaxScore(), dto2.getMaxScore());
        assertEquals(examResult2.isPassed(), dto2.isPassed());
        assertEquals(exam.getId(), dto2.getExamId());
        assertEquals(training.getNameEnglish(), dto2.getTrainingNameEnglish());
    }

    @Test
    void givenValidRequestDTO_whenSaveAndSendEmail_thenSaveRequestAndSendEmail() {
        ExamRequestDTO dto = new ExamRequestDTO();
        dto.setTrainingId(1L);
        dto.setSkipperId("user1");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setCompany("Company X");
        dto.setVatNumber("VAT123");
        dto.setEmail("JohnDoe@gmail.com");
        dto.setAddress("123 Street");

        Training training = new Training();
        training.setId(1L);
        training.setNameEnglish("Training 1");
        training.setExamPrice(50L);

        User user = new User();
        user.setUserId("user1");

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(training));
        when(userRepository.findByUserId("user1")).thenReturn(Optional.of(user));
        when(examRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(trainingAssignmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        Map<String, String> result = examService.saveAndSendEmail(dto);

        assertNotNull(result);
        assertEquals("Exam request submitted successfully", result.get("message"));

        verify(examRequestRepository).save(argThat(request ->
                "user1".equals(request.getSkipperId()) &&
                        request.getTrainingId().equals(1L) &&
                        "John".equals(request.getFirstName()) &&
                        "Doe".equals(request.getLastName()) &&
                        "Company X".equals(request.getCompany()) &&
                        "VAT123".equals(request.getVatNumber()) &&
                        "JohnDoe@gmail.com".equals(request.getEmail()) &&
                        "123 Street".equals(request.getAddress()) &&
                        request.getRequestDate() != null &&
                        request.getExamPrice().equals(50L)
        ));

        verify(trainingAssignmentRepository).save(argThat(assignment ->
                assignment.getTrainingId().equals(1L) &&
                        "user1".equals(assignment.getSkipperId()) &&
                        assignment.getAttemptsRemaining() == 2 &&
                        assignment.getDate() != null
        ));

        verify(mailSender).send(argThat((SimpleMailMessage message) ->
                "someone@periskal.be".equals(message.getTo()[0]) &&
                        "Exam Request from John Doe".equals(message.getSubject()) &&
                        message.getText().contains("Training: Training 1") &&
                        message.getText().contains("Exam Price: €50")
        ));
    }

    @Test
    void givenInvalidTrainingId_whenSaveAndSendEmail_thenThrowTrainingNotFoundException() {
        ExamRequestDTO dto = new ExamRequestDTO();
        dto.setTrainingId(999L);
        dto.setSkipperId("user1");

        when(trainingRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> examService.saveAndSendEmail(dto));
    }

    @Test
    void givenInvalidSkipperId_whenSaveAndSendEmail_thenThrowUserNotFoundException() {
        ExamRequestDTO dto = new ExamRequestDTO();
        dto.setTrainingId(1L);
        dto.setSkipperId("invalid");

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(new Training()));
        when(userRepository.findByUserId("invalid")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> examService.saveAndSendEmail(dto));
    }

    @Test
    void givenValidMultiExamRequestDTO_whenSaveAndSendEmailForMulti_thenSaveFleetRequestAndSendEmail() {
        ExamRequestDTO dto = new ExamRequestDTO();
        dto.setTrainingIds(List.of(1L, 2L));
        dto.setSkipperId("user1");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setCompany("Company X");
        dto.setVatNumber("VAT123");
        dto.setEmail("JohnDoe@gmail.com");
        dto.setAddress("123 Street");

        User user = new User();
        user.setUserId("user1");

        Training training1 = new Training();
        training1.setId(1L);
        training1.setNameEnglish("Training 1");
        training1.setProduct("Product 1");
        training1.setExamPrice(50L);
        Training training2 = new Training();
        training2.setId(2L);
        training2.setNameEnglish("Training 2");
        training2.setProduct("Product 2");
        training2.setExamPrice(100L);

        when(userRepository.findByUserId("user1")).thenReturn(Optional.of(user));
        when(trainingRepository.findById(1L)).thenReturn(Optional.of(training1));
        when(trainingRepository.findById(2L)).thenReturn(Optional.of(training2));
        when(fleetExamRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(fleetExamRequestDetailRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(trainingAssignmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        Map<String, String> result = examService.saveAndSendEmailForMulti(dto);

        assertNotNull(result);
        assertEquals("Exam requests submitted successfully", result.get("message"));
        verify(fleetExamRequestRepository, atLeastOnce()).save(any(FleetExamRequest.class));
        verify(fleetExamRequestDetailRepository, times(2)).save(any(FleetExamRequestDetail.class));
        verify(trainingAssignmentRepository, times(2)).save(any(TrainingAssignment.class));
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void givenValidBulkSkippersExamRequestDTO_whenSaveAndSendEmailForBulkSkippers_thenSaveFleetRequestAndSendEmail() {
        ExamRequestDTO dto = new ExamRequestDTO();
        dto.setTrainingId(1L);
        dto.setSkipperIds(List.of("user1", "user2"));
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setCompany("Company Y");
        dto.setVatNumber("VAT456");
        dto.setEmail("JaneSmith@gmail.com");
        dto.setAddress("456 Avenue");

        Training training = new Training();
        training.setId(1L);
        training.setNameEnglish("Training Bulk");
        training.setProduct("Product Bulk");
        training.setExamPrice(75L);

        User user1 = new User();
        user1.setUserId("user1");
        User user2 = new User();
        user2.setUserId("user2");

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(training));
        when(userRepository.findByUserId("user1")).thenReturn(Optional.of(user1));
        when(userRepository.findByUserId("user2")).thenReturn(Optional.of(user2));
        when(fleetExamRequestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(fleetExamRequestDetailRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(trainingAssignmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        Map<String, String> result = examService.saveAndSendEmailForBulkSkippers(dto);

        assertNotNull(result);
        assertEquals("Bulk skipper exam requests submitted successfully", result.get("message"));
        verify(fleetExamRequestRepository, atLeastOnce()).save(any(FleetExamRequest.class));
        verify(fleetExamRequestDetailRepository, times(2)).save(any(FleetExamRequestDetail.class));
        verify(trainingAssignmentRepository, times(2)).save(any(TrainingAssignment.class));
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    // region Helper Methods
    private Option createOption(Long id, boolean isCorrect) {
        Option option = new Option();
        option.setId(id);
        option.setIsCorrect(isCorrect);
        return option;
    }
    // endregion
}
package ap.periskal.backend.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ap.periskal.backend.dto.ExamDTO;
import ap.periskal.backend.dto.ExamRequestDTO;
import ap.periskal.backend.dto.ExamResultDTO;
import ap.periskal.backend.dto.ExamResultDetailsDTO;
import ap.periskal.backend.dto.OptionDTO;
import ap.periskal.backend.dto.QuestionDTO;
import ap.periskal.backend.dto.SubmittedExamDTO;
import ap.periskal.backend.exception.notfound.ExamNotFoundException;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.notfound.UserNotFoundException;
import ap.periskal.backend.exception.validation.exam.NoAttemptsLeftException;
import ap.periskal.backend.model.Exam;
import ap.periskal.backend.model.ExamRequest;
import ap.periskal.backend.model.ExamResult;
import ap.periskal.backend.model.FleetExamRequest;
import ap.periskal.backend.model.FleetExamRequestDetail;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Question;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.TrainingAssignment;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.ExamRepository;
import ap.periskal.backend.repository.ExamRequestRepository;
import ap.periskal.backend.repository.ExamResultRepository;
import ap.periskal.backend.repository.FleetExamRequestDetailRepository;
import ap.periskal.backend.repository.FleetExamRequestRepository;
import ap.periskal.backend.repository.TrainingAssignmentRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExamService {

        private final ExamRepository examRepository;
        private final TrainingRepository trainingRepository;
        private final UserRepository userRepository;
        private final ExamResultRepository examResultRepository;
        private final ExamRequestRepository examRequestRepository;
        private final TrainingAssignmentRepository trainingAssignmentRepository;
        private final FleetExamRequestRepository fleetExamRequestRepository;
        private final FleetExamRequestDetailRepository fleetExamRequestDetailRepository;
        private final JavaMailSender mailSender;

        public ExamDTO generateExam(Long trainingId, String userId) {
                Training training = trainingRepository.findById(trainingId)
                                .orElseThrow(() -> new TrainingNotFoundException(
                                                "Training not found with ID: " + trainingId));
                User user = userRepository.findByUserId(userId)
                                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
                List<TrainingAssignment> assignments = trainingAssignmentRepository
                                .findBySkipperIdAndTrainingIdAndAttemptsRemainingGreaterThan(user.getUserId(),
                                                training.getId(), 0);
                if (assignments.isEmpty()) {
                        throw new NoAttemptsLeftException("No remaining attempts for this training.");
                }
                TrainingAssignment selectedAssignment = assignments.get(0);

                List<Question> selectedQuestions = new ArrayList<>();

                for (Module module : training.getModules()) {
                        List<Question> moduleQuestions = new ArrayList<>(module.getQuestions());

                        Collections.shuffle(moduleQuestions);

                        long requestedAmount = module.getQuestionAmount() == null ? 0 : module.getQuestionAmount();
                        if (requestedAmount >= moduleQuestions.size()) {
                                selectedQuestions.addAll(moduleQuestions);
                        } else {

                                selectedQuestions.addAll(moduleQuestions.subList(0, (int) requestedAmount));
                        }
                }

                Exam exam = Exam.builder()
                                .training(training)
                                .user(user)
                                .assignment(selectedAssignment)
                                .questions(selectedQuestions)
                                .examDuration(training.getExamDuration())
                                .minimumScore(training.getMinimumExamScore())
                                .generatedAt(LocalDateTime.now())
                                .build();

                Exam savedExam = examRepository.save(exam);

                selectedAssignment.setAttemptsRemaining(selectedAssignment.getAttemptsRemaining() - 1);
                trainingAssignmentRepository.save(selectedAssignment);

                List<QuestionDTO> questions = selectedQuestions.stream().map(question -> {

                        QuestionDTO questionDTO = new QuestionDTO();

                        questionDTO.setId(question.getId());
                        questionDTO.setTextEnglish(question.getTextEnglish());
                        questionDTO.setTextGerman(question.getTextGerman());
                        questionDTO.setTextFrench(question.getTextFrench());
                        questionDTO.setTextDutch(question.getTextDutch());

                        questionDTO.setPictureEnglishBase64(encodeImage(question.getPictureEnglish()));
                        questionDTO.setPictureGermanBase64(encodeImage(question.getPictureGerman()));
                        questionDTO.setPictureFrenchBase64(encodeImage(question.getPictureFrench()));
                        questionDTO.setPictureDutchBase64(encodeImage(question.getPictureDutch()));

                        questionDTO.setPictureEnglish(question.getPictureEnglish());
                        questionDTO.setPictureGerman(question.getPictureGerman());
                        questionDTO.setPictureFrench(question.getPictureFrench());
                        questionDTO.setPictureDutch(question.getPictureDutch());

                        List<OptionDTO> options = question.getOptions().stream()
                                        .map(option -> OptionDTO.builder()
                                                        .id(option.getId())
                                                        .textEnglish(option.getTextEnglish())
                                                        .textGerman(option.getTextGerman())
                                                        .textFrench(option.getTextFrench())
                                                        .textDutch(option.getTextDutch())
                                                        .isCorrect(option.getIsCorrect())
                                                        .build())
                                        .toList();

                        questionDTO.setOptions(options);

                        return questionDTO;
                }).collect(Collectors.toList());

                ExamDTO examDTO = ExamDTO.builder()
                                .id(savedExam.getId())
                                .trainingId(savedExam.getTraining().getId())
                                .questions(questions)
                                .userId(savedExam.getUser().getUserId())
                                .examDuration(savedExam.getExamDuration())
                                .minimumScore(savedExam.getMinimumScore())
                                .generatedAt(savedExam.getGeneratedAt())
                                .build();

                return examDTO;
        }

        public ExamResultDTO evaluateAndSaveResult(SubmittedExamDTO submitted) {
                Exam exam = examRepository.findById(submitted.getExamId())
                                .orElseThrow(() -> new ExamNotFoundException("Exam not found"));

                LocalDateTime submittedAt = LocalDateTime.now();
                Duration timeTaken = Duration.between(exam.getGeneratedAt(), submittedAt);
                boolean isOvertime = timeTaken.toMinutes() > exam.getExamDuration();

                int score = 0;
                int maxScore = exam.getQuestions().size();

                for (Question question : exam.getQuestions()) {
                        List<Long> selectedOptionIds = submitted.getAnswers().getOrDefault(question.getId(), List.of());
                        boolean allCorrect = question.getOptions().stream()
                                        .allMatch(opt -> opt.getIsCorrect()
                                                        .equals(selectedOptionIds.contains(opt.getId())));
                        if (allCorrect)
                                score++;
                }

                double percentage = (double) score / maxScore * 100;
                boolean passed = (percentage >= exam.getMinimumScore()) && !isOvertime;

                ExamResult result = ExamResult.builder()
                                .exam(exam)
                                .user(exam.getUser())
                                .score(score)
                                .maxScore(maxScore)
                                .passed(passed)
                                .submittedAt(submittedAt)
                                .build();

                examResultRepository.save(result);

                return ExamResultDTO.builder()
                                .score(score)
                                .maxScore(maxScore)
                                .passed(result.isPassed())
                                .submittedAt(result.getSubmittedAt())
                                .isOvertime(isOvertime)
                                .build();
        }

        private String encodeImage(Byte[] imageBytes) {
                if (imageBytes == null)
                        return null;

                byte[] primitiveBytes = new byte[imageBytes.length];
                for (int i = 0; i < imageBytes.length; i++) {
                        primitiveBytes[i] = imageBytes[i];
                }

                return Base64.getEncoder().encodeToString(primitiveBytes);
        }

        public List<ExamResultDetailsDTO> getResultsForUser(String userId) {
                List<ExamResult> results = examResultRepository.findByUser_UserId(userId);

                return results.stream().map(result -> ExamResultDetailsDTO.builder()
                                .submittedAt(result.getSubmittedAt())
                                .score(result.getScore())
                                .maxScore(result.getMaxScore())
                                .passed(result.isPassed())
                                .examId(result.getExam().getId())
                                .trainingNameEnglish(result.getExam().getTraining().getNameEnglish())
                                .trainingNameDutch(result.getExam().getTraining().getNameDutch())
                                .trainingNameFrench(result.getExam().getTraining().getNameFrench())
                                .trainingNameGerman(result.getExam().getTraining().getNameGerman())
                                .build()).toList();
        }

        public Map<String, String> saveAndSendEmail(ExamRequestDTO dto) {
                Training training = trainingRepository.findById(dto.getTrainingId())
                                .orElseThrow(() -> new TrainingNotFoundException(
                                                "Training not found with ID: " + dto.getTrainingId()));

                User skipper = userRepository.findByUserId(dto.getSkipperId())
                                .orElseThrow(() -> new UserNotFoundException(
                                                "Skipper not found with ID: " + dto.getSkipperId()));

                ExamRequest request = new ExamRequest();
                request.setSkipperId(dto.getSkipperId());
                request.setTrainingId(dto.getTrainingId());
                request.setFirstName(dto.getFirstName());
                request.setLastName(dto.getLastName());
                request.setCompany(dto.getCompany());
                request.setVatNumber(dto.getVatNumber());
                request.setAddress(dto.getAddress());
                request.setEmail(dto.getEmail());
                request.setRequestDate(LocalDateTime.now());
                request.setExamPrice(training.getExamPrice() != null ? training.getExamPrice() : 0L);
                examRequestRepository.save(request);

                TrainingAssignment assignment = new TrainingAssignment();
                assignment.setTrainingId(training.getId());
                assignment.setSkipperId(skipper.getUserId());
                assignment.setDate(LocalDateTime.now());
                assignment.setAttemptsRemaining(2);
                trainingAssignmentRepository.save(assignment);

                String to = "someone@periskal.be";
                String subject = "Exam Request from " + dto.getFirstName() + " " + dto.getLastName();
                String body = "A new exam request has been submitted:\n" +
                                "Skipper: " + dto.getFirstName() + " " + dto.getLastName() + "\n" +
                                "Training: " + training.getNameEnglish() + "\n" +
                                "Company: " + (dto.getCompany() != null ? dto.getCompany() : "N/A") + "\n" +
                                "VAT Number: " + (dto.getVatNumber() != null ? dto.getVatNumber() : "N/A") + "\n" +
                                "Product: " + (training.getProduct() != null ? training.getProduct() : "N/A") + "\n" +
                                "Email: " + (dto.getEmail() != null ? dto.getEmail() : "N/A") + "\n" +
                                "Address: " + dto.getAddress() + "\n" +
                                "Exam Price: €" + (request.getExamPrice() != null ? request.getExamPrice() : "N/A");

                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("periskal@academy.com");
                message.setTo(to);
                message.setSubject(subject);
                message.setText(body);
                mailSender.send(message);

                return Map.of("message", "Exam request submitted successfully");
        }

        public Map<String, String> saveAndSendEmailForMulti(ExamRequestDTO dto) {
                User skipper = userRepository.findByUserId(dto.getSkipperId())
                                .orElseThrow(() -> new UserNotFoundException(
                                                "Skipper not found with ID: " + dto.getSkipperId()));

                FleetExamRequest fleetRequest = new FleetExamRequest();
                fleetRequest.setFirstName(dto.getFirstName());
                fleetRequest.setLastName(dto.getLastName());
                fleetRequest.setCompany(dto.getCompany());
                fleetRequest.setVatNumber(dto.getVatNumber());
                fleetRequest.setEmail(dto.getEmail());
                fleetRequest.setAddress(dto.getAddress());
                fleetRequest.setRequestDate(LocalDateTime.now());
                fleetRequest.setTotalExamPrice(0L);
                fleetExamRequestRepository.save(fleetRequest);

                List<Training> trainings = new ArrayList<>();
                long totalExamPrice = 0;

                for (Long trainingId : dto.getTrainingIds()) {
                        Training training = trainingRepository.findById(trainingId)
                                        .orElseThrow(() -> new TrainingNotFoundException(
                                                        "Training not found with ID: " + trainingId));

                        FleetExamRequestDetail detail = new FleetExamRequestDetail();
                        detail.setFleetExamRequest(fleetRequest);
                        detail.setSkipperId(skipper.getUserId());
                        detail.setTrainingId(trainingId);
                        detail.setExamPrice(training.getExamPrice() != null ? training.getExamPrice() : 0L);
                        fleetExamRequestDetailRepository.save(detail);

                        TrainingAssignment assignment = new TrainingAssignment();
                        assignment.setTrainingId(training.getId());
                        assignment.setSkipperId(skipper.getUserId());
                        assignment.setDate(LocalDateTime.now());
                        assignment.setAttemptsRemaining(2);
                        trainingAssignmentRepository.save(assignment);

                        trainings.add(training);
                        totalExamPrice += training.getExamPrice() != null ? training.getExamPrice() : 0;
                }

                fleetRequest.setTotalExamPrice(totalExamPrice);
                fleetExamRequestRepository.save(fleetRequest);

                String to = "someone@periskal.be";
                String subject = "Exam Request by Fleet Manager " + dto.getFirstName() + " " + dto.getLastName();
                StringBuilder body = new StringBuilder();
                body.append("A new exam request has been submitted:\n\n");
                body.append("Fleet Manager: ").append(dto.getFirstName()).append(" ").append(dto.getLastName())
                                .append("\n");
                body.append("SkipperID: ").append(skipper.getUserId()).append("\n");
                body.append("Company: ").append(dto.getCompany() != null ? dto.getCompany() : "N/A").append("\n");
                body.append("VAT Number: ").append(dto.getVatNumber() != null ? dto.getVatNumber() : "N/A")
                                .append("\n");
                body.append("Email: ").append(dto.getEmail() != null ? dto.getEmail() : "N/A").append("\n");
                body.append("Address: ").append(dto.getAddress() != null ? dto.getAddress() : "N/A").append("\n\n");
                body.append("Trainings Requested:\n");
                for (Training training : trainings) {
                        body.append("- ").append(training.getNameEnglish())
                                        .append(" (Product: ").append(training.getProduct())
                                        .append(", Exam Price: €").append(training.getExamPrice()).append(")\n");
                }
                body.append("\nTotal Exam Price: €").append(totalExamPrice);

                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("periskal@academy.com");
                message.setTo(to);
                message.setSubject(subject);
                message.setText(body.toString());
                mailSender.send(message);

                return Map.of("message", "Exam requests submitted successfully");
        }

        @Transactional
        public Map<String, String> saveAndSendEmailForBulkSkippers(ExamRequestDTO dto) {
                Training training = trainingRepository.findById(dto.getTrainingId())
                                .orElseThrow(() -> new TrainingNotFoundException(
                                                "Training not found with ID: " + dto.getTrainingId()));

                List<String> skipperIds = dto.getSkipperIds();
                if (skipperIds == null || skipperIds.isEmpty()) {
                        throw new IllegalArgumentException("At least one skipper ID must be provided");
                }

                FleetExamRequest fleetRequest = new FleetExamRequest();
                fleetRequest.setFirstName(dto.getFirstName());
                fleetRequest.setLastName(dto.getLastName());
                fleetRequest.setCompany(dto.getCompany());
                fleetRequest.setVatNumber(dto.getVatNumber());
                fleetRequest.setEmail(dto.getEmail());
                fleetRequest.setAddress(dto.getAddress());
                fleetRequest.setRequestDate(LocalDateTime.now());
                fleetRequest.setTotalExamPrice(0L);
                fleetExamRequestRepository.save(fleetRequest);

                List<User> skippers = new ArrayList<>();
                long totalExamPrice = 0;

                for (String skipperId : skipperIds) {
                        User skipper = userRepository.findByUserId(skipperId)
                                        .orElseThrow(() -> new UserNotFoundException(
                                                        "Skipper not found with ID: " + skipperId));

                        FleetExamRequestDetail detail = new FleetExamRequestDetail();
                        detail.setFleetExamRequest(fleetRequest);
                        detail.setSkipperId(skipperId);
                        detail.setTrainingId(training.getId());
                        detail.setExamPrice(training.getExamPrice() != null ? training.getExamPrice() : 0L);
                        fleetExamRequestDetailRepository.save(detail);

                        TrainingAssignment assignment = new TrainingAssignment();
                        assignment.setTrainingId(training.getId());
                        assignment.setSkipperId(skipper.getUserId());
                        assignment.setDate(LocalDateTime.now());
                        assignment.setAttemptsRemaining(2);
                        trainingAssignmentRepository.save(assignment);

                        skippers.add(skipper);
                        totalExamPrice += training.getExamPrice() != null ? training.getExamPrice() : 0;
                }

                fleetRequest.setTotalExamPrice(totalExamPrice);
                fleetExamRequestRepository.save(fleetRequest);

                String to = "someone@periskal.be";
                String subject = "Bulk Skipper Exam Request for Training: " + training.getNameEnglish();
                StringBuilder body = new StringBuilder();
                body.append("A new bulk skipper exam request has been submitted:\n\n");
                body.append("Training: ").append(training.getNameEnglish()).append("\n");
                body.append("Product: ").append(training.getProduct() != null ? training.getProduct() : "N/A")
                                .append("\n");
                body.append("Exam Price per Skipper: €")
                                .append(training.getExamPrice() != null ? training.getExamPrice() : 0).append("\n\n");
                body.append("Skippers Assigned:\n");
                for (User skipper : skippers) {
                        body.append("- ID: ").append(skipper.getUserId()).append("\n");
                }
                body.append("\nBilling Details:\n");
                body.append("Fleet Manager: ").append(dto.getFirstName()).append(" ").append(dto.getLastName())
                                .append("\n");
                body.append("Company: ").append(dto.getCompany() != null ? dto.getCompany() : "N/A").append("\n");
                body.append("VAT Number: ").append(dto.getVatNumber() != null ? dto.getVatNumber() : "N/A")
                                .append("\n");
                body.append("Email: ").append(dto.getEmail() != null ? dto.getEmail() : "N/A").append("\n");
                body.append("Address: ").append(dto.getAddress() != null ? dto.getAddress() : "N/A").append("\n\n");
                body.append("Total Price: €").append(totalExamPrice);

                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("periskal@academy.com");
                message.setTo(to);
                message.setSubject(subject);
                message.setText(body.toString());
                mailSender.send(message);

                return Map.of("message", "Bulk skipper exam requests submitted successfully");
        }
}

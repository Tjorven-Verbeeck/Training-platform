package ap.periskal.backend.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.ExamDTO;
import ap.periskal.backend.dto.ExamResultDTO;
import ap.periskal.backend.dto.ExamResultDetailsDTO;
import ap.periskal.backend.dto.OptionDTO;
import ap.periskal.backend.dto.QuestionDTO;
import ap.periskal.backend.dto.SubmittedExamDTO;
import ap.periskal.backend.exception.notfound.TrainingNotFoundException;
import ap.periskal.backend.exception.notfound.UserNotFoundException;
import ap.periskal.backend.model.Exam;
import ap.periskal.backend.model.ExamResult;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Question;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.ExamRepository;
import ap.periskal.backend.repository.ExamResultRepository;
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

        public ExamDTO generateExam(Long trainingId, String userId) {
                Training training = trainingRepository.findById(trainingId)
                                .orElseThrow(() -> new TrainingNotFoundException(
                                                "Training not found with ID: " + trainingId));

                User user = userRepository.findByUserId(userId)
                                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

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
                                .questions(selectedQuestions)
                                .examDuration(training.getExamDuration())
                                .minimumScore(training.getMinimumExamScore())
                                .generatedAt(LocalDateTime.now())
                                .build();

                Exam savedExam = examRepository.save(exam);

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
                                        .collect(Collectors.toList());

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
                                .orElseThrow(() -> new RuntimeException("Exam not found"));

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

                ExamResult result = ExamResult.builder()
                                .exam(exam)
                                .user(exam.getUser())
                                .score(score)
                                .maxScore(maxScore)
                                .passed(percentage >= exam.getMinimumScore())
                                .submittedAt(LocalDateTime.now())
                                .build();

                examResultRepository.save(result);

                return ExamResultDTO.builder()
                                .score(score)
                                .maxScore(maxScore)
                                .passed(result.isPassed())
                                .submittedAt(result.getSubmittedAt())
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

                System.out.println("\n\n\n\n\n\n\n"+results+"\n\n\n\n\n\n\n\n\n");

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
                        .build()
                ).collect(Collectors.toList());
    }

}

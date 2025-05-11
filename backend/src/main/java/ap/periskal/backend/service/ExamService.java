package ap.periskal.backend.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import ap.periskal.backend.dto.ExamDTO;
import ap.periskal.backend.model.Exam;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Question;
import ap.periskal.backend.model.Training;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.ExamRepository;
import ap.periskal.backend.repository.TrainingRepository;
import ap.periskal.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final TrainingRepository trainingRepository;
    private final UserRepository userRepository;

    public ExamDTO generateExam(Long trainingId, String userId) {
        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new RuntimeException("Training not found"));

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Question> selectedQuestions = new ArrayList<>();

        for (Module module : training.getModules()) {
            List<Question> moduleQuestions = new ArrayList<>(module.getQuestions());

            // Shuffle for randomness
            Collections.shuffle(moduleQuestions);

            long requestedAmount = module.getQuestionAmount() == null ? 0 : module.getQuestionAmount();
            if (requestedAmount >= moduleQuestions.size()) {
                selectedQuestions.addAll(moduleQuestions); // Use all
            } else {
                // Pick unique questions
                selectedQuestions.addAll(moduleQuestions.subList(0, (int) requestedAmount));
            }
        }

        // Create and save the exam
        Exam exam = Exam.builder()
                .training(training)
                .user(user)
                .questions(selectedQuestions)
                .examDuration(training.getExamDuration())
                .minimumScore(training.getMinimumExamScore())
                .generatedAt(LocalDateTime.now())
                .build();

        Exam savedExam = examRepository.save(exam);

        // Map to ExamDTO before returning
        return ExamDTO.builder()
                .id(savedExam.getId())
                .trainingId(savedExam.getTraining().getId())
                .userId(savedExam.getUser().getId())
                .examDuration(savedExam.getExamDuration())
                .minimumScore(savedExam.getMinimumScore())
                .generatedAt(savedExam.getGeneratedAt())
                .build();
    }
}

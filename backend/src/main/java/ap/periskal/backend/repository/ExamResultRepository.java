package ap.periskal.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ap.periskal.backend.model.ExamResult;

public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {

    Optional<ExamResult> findByUser_UserIdAndExam_IdAndPassedTrue(String userId, Long examId);

    List<ExamResult> findByUser_UserId(String userId);

}

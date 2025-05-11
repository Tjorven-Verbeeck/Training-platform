package ap.periskal.backend.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Exam;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    Optional<Exam> findByTrainingIdAndGeneratedAt(Long trainingId, LocalDateTime generatedAt);
    
}

package ap.periskal.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ap.periskal.backend.model.ExamRequest;

public interface ExamRequestRepository extends JpaRepository<ExamRequest, Long> {
}
package ap.periskal.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ap.periskal.backend.model.ExamResult;

public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {

}

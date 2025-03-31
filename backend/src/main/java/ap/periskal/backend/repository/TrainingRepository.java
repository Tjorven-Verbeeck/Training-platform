package ap.periskal.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Training;

@Repository
public interface TrainingRepository extends JpaRepository<Training, Long> {
    List<Training> findByActiveTrue();

    Optional<Training> findByIdAndActiveTrue(Long id);

    boolean existsByNameEnglish(String nameEnglish);
}
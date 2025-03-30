package ap.periskal.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Training;

@Repository
public interface TrainingRepository extends ListCrudRepository<Training, Long> {
    List<Training> findByActiveTrue();

    Optional<Training> findByIdAndActiveTrue(Long id);
}
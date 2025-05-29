package ap.periskal.backend.repository;

import java.util.List;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.TrainingAssignment;

@Repository
public interface TrainingAssignmentRepository extends ListCrudRepository<TrainingAssignment, Long> {

    List<TrainingAssignment> findBySkipperId(String skipperId);

    List<TrainingAssignment> findByTrainingId(Long trainingId);

    List<TrainingAssignment> findBySkipperIdAndTrainingIdAndAttemptsRemainingGreaterThan(String skipperId, Long trainingId, int i);
}

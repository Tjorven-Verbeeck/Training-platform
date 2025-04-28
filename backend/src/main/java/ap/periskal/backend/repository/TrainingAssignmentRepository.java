package ap.periskal.backend.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.TrainingAssignment;

@Repository
public interface TrainingAssignmentRepository extends ListCrudRepository<TrainingAssignment, Long> {

}

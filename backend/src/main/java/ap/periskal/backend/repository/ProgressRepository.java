package ap.periskal.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Progress;
import ap.periskal.backend.model.User;

@Repository
public interface ProgressRepository extends ListCrudRepository<Progress, Long> {
    Optional<Progress> findByUserAndComponent(User user, Component component);

    List<Progress> findByUser(User user);

    List<Progress> findByUserAndComponentIn(User user, List<Component> components);

}

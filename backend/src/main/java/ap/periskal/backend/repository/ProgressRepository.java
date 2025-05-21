package ap.periskal.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Progress;
import ap.periskal.backend.model.User;

@Repository
public interface ProgressRepository extends ListCrudRepository<Progress, Long> {
    Optional<Progress> findByUserAndModule(User user, Module module);

    List<Progress> findByUser(User user);

    List<Progress> findByUserAndModuleIn(User user, List<Module> modules);

}

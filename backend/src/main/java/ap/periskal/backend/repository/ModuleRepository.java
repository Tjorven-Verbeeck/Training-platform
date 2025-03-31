package ap.periskal.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Module;

@Repository
public interface ModuleRepository extends ListCrudRepository<Module, Long> {

    List<Module> findByTraining_IdAndActiveTrue(Long id);

    List<Module> findByTraining_id(Long id);
}

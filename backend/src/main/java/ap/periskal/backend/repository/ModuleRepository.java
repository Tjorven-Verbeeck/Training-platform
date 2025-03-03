package ap.periskal.backend.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Module;

@Repository
public interface ModuleRepository extends ListCrudRepository<Module, Long> {

}

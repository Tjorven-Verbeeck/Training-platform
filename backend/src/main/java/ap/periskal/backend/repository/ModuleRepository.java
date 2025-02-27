package ap.periskal.backend.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModuleRepository extends ListCrudRepository<Module, Long> {

}

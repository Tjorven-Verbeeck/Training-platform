package ap.periskal.backend.repository;

import java.util.List;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Component;

@Repository
public interface ComponentRepository extends ListCrudRepository<Component, Long> {
    List<Component> findByModuleId(Long moduleId);

    List<Component> findByModuleIdAndActiveTrue(Long moduleId);

    List<Component> findByModuleInAndActiveTrue(List<Module> modules);

}

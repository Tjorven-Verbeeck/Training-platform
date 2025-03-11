package ap.periskal.backend.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Component;

@Repository
public interface ComponentRepository extends ListCrudRepository<Component, Long> {

}

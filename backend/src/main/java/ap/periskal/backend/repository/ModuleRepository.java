package ap.periskal.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Module;

@Repository
public interface ModuleRepository extends JpaRepository<Module, Long> {

    List<Module> findByTraining_IdAndActiveTrue(Long id);

    List<Module> findByTraining_id(Long id);
}

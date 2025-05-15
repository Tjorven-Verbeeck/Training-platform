package ap.periskal.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Certificate;

@Repository
public interface CertificateRepository extends ListCrudRepository<Certificate, Long> {

    List<Certificate> findByUserId(String userId);

    Optional<Certificate> findByTrainingIdAndUserId(Long trainingId, String userId);
}

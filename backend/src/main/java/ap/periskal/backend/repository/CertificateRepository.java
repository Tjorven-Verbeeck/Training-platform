package ap.periskal.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Certificate;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    List<Certificate> findByUserId(String userId);

    Optional<Certificate> findByTrainingIdAndUserId(Long trainingId, String userId);
}

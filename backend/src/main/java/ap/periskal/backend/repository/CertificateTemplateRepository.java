package ap.periskal.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.CertificateTemplate;

@Repository
public interface CertificateTemplateRepository extends JpaRepository<CertificateTemplate, Long> {

}

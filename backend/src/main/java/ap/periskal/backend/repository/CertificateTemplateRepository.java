package ap.periskal.backend.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.CertificateTemplate;

@Repository
public interface CertificateTemplateRepository extends ListCrudRepository<CertificateTemplate, Long> {

}

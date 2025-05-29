package ap.periskal.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ap.periskal.backend.model.Faq;

public interface FaqRepository extends JpaRepository<Faq, Long> {
    List<Faq> findByLanguage(String language);
}

package ap.periskal.backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.TestMessage;

@Repository
public interface TestMessageRepo extends JpaRepository<TestMessage, Long> {
}

package ap.periskal.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Response;
import ap.periskal.backend.model.Ticket;

@Repository
public interface ResponseRepository extends JpaRepository<Response, Long> {
    List<Response> findByTicket(Ticket ticket);
}

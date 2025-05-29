package ap.periskal.backend.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.Ticket;

@Repository
public interface TicketRepository extends ListCrudRepository<Ticket, Long> {

}

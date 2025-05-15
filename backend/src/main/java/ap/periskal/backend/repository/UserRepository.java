package ap.periskal.backend.repository;

import java.util.Optional;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import ap.periskal.backend.model.User;

@Repository
public interface UserRepository extends ListCrudRepository<User, String> {

    Optional<User> findByUserId(String userId);

}

package ap.periskal.backend.service;

import org.springframework.stereotype.Service;

import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getOrCreateUser(String userId) {
        return userRepository.findByUserId(userId).orElseGet(() -> {
            User user = new User();
            user.setUserId(userId);
            return userRepository.save(user);
        });
    }

}

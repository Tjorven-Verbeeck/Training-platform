package ap.periskal.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.UserRepository;
import jakarta.transaction.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Transactional
public class UserServiceTest {

    private UserService userService;

    private UserRepository userRepository;

    public UserServiceTest(UserService userService, UserRepository userRepository) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void getOrCreateUser_shouldCreateNewUserIfNotExists() {

        String userId = "user123";

        User user = userService.getOrCreateUser(userId);

        assertThat(user).isNotNull();
        assertThat(user.getUserId()).isEqualTo(userId);
        assertThat(userRepository.findByUserId(userId)).isPresent();
    }

    @Test
    void getOrCreateUser_shouldReturnExistingUserIfExists() {

        String userId = "existingUser";
        User existing = new User();
        existing.setUserId(userId);
        userRepository.save(existing);

        User fetched = userService.getOrCreateUser(userId);

        assertThat(fetched).isNotNull();
        assertThat(fetched.getUserId()).isEqualTo(existing.getUserId());
        assertThat(fetched.getUserId()).isEqualTo(userId);
    }
}

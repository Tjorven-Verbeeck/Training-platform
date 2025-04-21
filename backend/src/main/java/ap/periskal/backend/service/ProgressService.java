package ap.periskal.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Progress;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ProgressRepository;
import ap.periskal.backend.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ProgressService {

    private final UserRepository userRepository;
    private final ProgressRepository progressRepository;
    private final ComponentRepository componentRepository;

    public ProgressService(UserRepository userRepository, ProgressRepository progressRepository,
            ComponentRepository componentRepository) {
        this.userRepository = userRepository;
        this.progressRepository = progressRepository;
        this.componentRepository = componentRepository;
    }

    public Progress updateProgress(String userId, Long componentId, boolean completed) {
        User user = userRepository.findByUserId(userId).orElseThrow();
        Component component = componentRepository.findById(componentId).orElseThrow();

        Progress progress = progressRepository.findByUserAndComponent(user, component)
                .orElseGet(() -> new Progress());

        progress.setUser(user);
        progress.setComponent(component);
        progress.setCompleted(completed);
        progress.setCompletedAt(completed ? LocalDateTime.now() : null);

        return progressRepository.save(progress);
    }

}

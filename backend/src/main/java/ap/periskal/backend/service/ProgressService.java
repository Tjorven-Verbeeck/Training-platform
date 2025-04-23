package ap.periskal.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import ap.periskal.backend.model.Module;
import ap.periskal.backend.model.Component;
import ap.periskal.backend.model.Progress;
import ap.periskal.backend.model.User;
import ap.periskal.backend.repository.ComponentRepository;
import ap.periskal.backend.repository.ModuleRepository;
import ap.periskal.backend.repository.ProgressRepository;
import ap.periskal.backend.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ProgressService {

    private final UserRepository userRepository;
    private final ProgressRepository progressRepository;
    private final ComponentRepository componentRepository;
    private final ModuleRepository moduleRepository;

    public ProgressService(UserRepository userRepository, ProgressRepository progressRepository,
            ComponentRepository componentRepository, ModuleRepository moduleRepository) {
        this.userRepository = userRepository;
        this.progressRepository = progressRepository;
        this.componentRepository = componentRepository;
        this.moduleRepository = moduleRepository;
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

    public int calculateModuleProgress(Long moduleId, String userId) {
        Optional<User> optionalUser = userRepository.findByUserId(userId);
        if (optionalUser.isEmpty()) {
            return 0;
        }

        User user = optionalUser.get();

        List<Component> components = componentRepository.findByModuleIdAndActiveTrue(moduleId);
        if (components.isEmpty())
            return 0;

        long completedCount = progressRepository
                .findByUserAndComponentIn(user, components)
                .stream()
                .filter(Progress::isCompleted)
                .count();

        return (int) Math.round((completedCount * 100.0) / components.size());
    }

    public int calculateTrainingProgress(Long trainingId, String userId) {
        Optional<User> optionalUser = userRepository.findByUserId(userId);
        if (optionalUser.isEmpty()) {
            return 0;
        }

        User user = optionalUser.get();

        List<Module> modules = moduleRepository.findByTraining_IdAndActiveTrue(trainingId);

        if (modules.isEmpty())
            return 0;

        List<Component> components = componentRepository.findByModuleInAndActiveTrue(modules);

        if (components.isEmpty())
            return 0;

        List<Progress> progresses = progressRepository.findByUserAndComponentIn(user, components);

        long completedCount = progresses.stream()
                .filter(Progress::isCompleted)
                .count();

        return (int) Math.round((completedCount * 100.0) / components.size());
    }

    public LocalDateTime getLatestProgressTimeForModule(Long moduleId, String userId) {
        User user = userRepository.findByUserId(userId).orElse(null);
        if (user == null)
            return null;

        List<Component> components = componentRepository.findByModuleIdAndActiveTrue(moduleId);
        if (components.isEmpty())
            return null;

        return progressRepository.findByUserAndComponentIn(user, components).stream()
                .map(Progress::getCompletedAt)
                .filter(time -> time != null)
                .max(LocalDateTime::compareTo)
                .orElse(null);
    }

    public LocalDateTime getLatestProgressTimeForTraining(Long trainingId, String userId) {
        User user = userRepository.findByUserId(userId).orElse(null);
        if (user == null)
            return null;

        List<Module> modules = moduleRepository.findByTraining_IdAndActiveTrue(trainingId);
        if (modules.isEmpty())
            return null;

        List<Component> components = componentRepository.findByModuleInAndActiveTrue(modules);
        if (components.isEmpty())
            return null;

        return progressRepository.findByUserAndComponentIn(user, components).stream()
                .map(Progress::getCompletedAt)
                .filter(time -> time != null)
                .max(LocalDateTime::compareTo)
                .orElse(null);
    }

}

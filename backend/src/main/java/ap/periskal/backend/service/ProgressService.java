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

    public Progress updateProgress(String userId, Long moduleId, boolean completed) {
        User user = userRepository.findByUserId(userId).orElseThrow();
        Module module = moduleRepository.findById(moduleId).orElseThrow();

        Progress progress = progressRepository.findByUserAndModule(user, module)
                .orElseGet(Progress::new);

        progress.setUser(user);
        progress.setModule(module);
        progress.setCompleted(completed);
        progress.setCompletedAt(completed ? LocalDateTime.now() : null);

        return progressRepository.save(progress);
    }

    public boolean checkModuleProgress(Module module, String userId) {
        Optional<User> optionalUser = userRepository.findByUserId(userId);
        if (optionalUser.isEmpty()) {
            return false;
        }

        User user = optionalUser.get();

        List<Component> components = componentRepository.findByModuleIdAndActiveTrue(module.getId());
        if (components.isEmpty())
            return false;

        Progress progress = progressRepository.findByUserAndModule(user, module)
                .orElseGet(Progress::new);
        ;

        return progress.isCompleted();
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

        List<Progress> progresses = progressRepository.findByUserAndModuleIn(user, modules);

        long completedCount = progresses.stream()
                .filter(Progress::isCompleted)
                .count();

        return (int) Math.round((completedCount * 100.0) / modules.size());
    }

    public LocalDateTime getLatestProgressTimeForModule(Long trainingId, String userId) {
        User user = userRepository.findByUserId(userId).orElse(null);
        if (user == null)
            return null;

        List<Module> modules = moduleRepository.findByTraining_IdAndActiveTrue(trainingId);
        if (modules.isEmpty())
            return null;

        return progressRepository.findByUserAndModuleIn(user, modules).stream()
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

        return progressRepository.findByUserAndModuleIn(user, modules).stream()
                .map(Progress::getCompletedAt)
                .filter(time -> time != null)
                .max(LocalDateTime::compareTo)
                .orElse(null);
    }

}

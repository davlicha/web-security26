package ua.chnu.gym.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ua.chnu.gym.model.AuditAction;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.repository.WorkoutRepository;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final AuditLogService auditLogService;
    private final AuditorAware<String> auditorAware;

    public List<Workout> getAll() {
        return workoutRepository.findAll();
    }

    public Workout getById(String id) {
        return workoutRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Workout not found: " + id));
    }

    /** Тренування, створені поточним користувачем (email із JWT). */
    public List<Workout> getMine() {
        String me = auditorAware.getCurrentAuditor().orElseThrow();
        return workoutRepository.findByCreatedBy(me);
    }

    public Workout create(Workout workout) {
        workout.setId(null);
        workout.setVersion(null);
        Workout saved = workoutRepository.save(workout);
        auditLogService.record(AuditAction.CREATE, saved);
        return saved;
    }

    public Workout update(String id, Workout workout) {
        Workout existing = getById(id);
        existing.setTitle(workout.getTitle());
        existing.setMuscleGroup(workout.getMuscleGroup());
        existing.setDurationMinutes(workout.getDurationMinutes());
        existing.setDifficulty(workout.getDifficulty());
        Workout saved = workoutRepository.save(existing);
        auditLogService.record(AuditAction.UPDATE, saved);
        return saved;
    }

    public void delete(String id) {
        Workout existing = getById(id);
        workoutRepository.delete(existing);
        auditLogService.record(AuditAction.DELETE, existing);
    }
}

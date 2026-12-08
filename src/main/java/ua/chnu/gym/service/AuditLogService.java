package ua.chnu.gym.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ua.chnu.gym.model.AuditAction;
import ua.chnu.gym.model.AuditLog;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.repository.AuditLogRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public void record(AuditAction action, Workout workout) {
        AuditLog entry = auditLogRepository.save(new AuditLog(action, workout));
        log.info("AUDIT {} workout '{}' ({}) by {}",
                entry.getAction(), entry.getWorkoutTitle(), entry.getWorkoutId(), entry.getPerformedBy());
    }

    public List<AuditLog> getAll() {
        return auditLogRepository.findAllByOrderByPerformedAtDesc();
    }

    public List<AuditLog> getForWorkout(String workoutId) {
        return auditLogRepository.findByWorkoutIdOrderByPerformedAtDesc(workoutId);
    }

    public List<AuditLog> getByUser(String email) {
        return auditLogRepository.findByPerformedByOrderByPerformedAtDesc(email);
    }
}

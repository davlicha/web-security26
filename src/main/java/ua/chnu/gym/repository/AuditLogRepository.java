package ua.chnu.gym.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ua.chnu.gym.model.AuditLog;

import java.util.List;

public interface AuditLogRepository extends MongoRepository<AuditLog, String> {

    List<AuditLog> findAllByOrderByPerformedAtDesc();

    List<AuditLog> findByWorkoutIdOrderByPerformedAtDesc(String workoutId);

    List<AuditLog> findByPerformedByOrderByPerformedAtDesc(String performedBy);
}

package ua.chnu.gym.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Журнал дій над тренуваннями. Хто і коли — заповнює Spring Data Auditing
 * з користувача, отриманого з JWT (через AuditorAwareImpl).
 * Потрібен, бо після DELETE самого документа вже немає, а слід має лишитися.
 */
@Getter
@Setter
@NoArgsConstructor
@Document("audit_log")
public class AuditLog {

    @Id
    private String id;
    private AuditAction action;
    private String workoutId;
    private String workoutTitle;

    @CreatedBy
    private String performedBy;

    @CreatedDate
    private LocalDateTime performedAt;

    public AuditLog(AuditAction action, Workout workout) {
        this.action = action;
        this.workoutId = workout.getId();
        this.workoutTitle = workout.getTitle();
    }
}

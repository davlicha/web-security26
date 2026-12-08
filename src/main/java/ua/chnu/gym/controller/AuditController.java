package ua.chnu.gym.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.chnu.gym.model.AuditLog;
import ua.chnu.gym.service.AuditLogService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogService auditLogService;

    /** Весь журнал (або дії одного користувача) — бачить тільки власник залу. */
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping
    public List<AuditLog> getAll(@RequestParam(required = false) String user) {
        return user == null ? auditLogService.getAll() : auditLogService.getByUser(user);
    }

    /** Історія одного тренування — тренер і власник. */
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    @GetMapping("/workouts/{workoutId}")
    public List<AuditLog> getForWorkout(@PathVariable String workoutId) {
        return auditLogService.getForWorkout(workoutId);
    }
}

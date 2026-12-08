package ua.chnu.gym;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import ua.chnu.gym.config.AuditorAwareImpl;
import ua.chnu.gym.model.AuditAction;
import ua.chnu.gym.model.AuditLog;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.repository.AuditLogRepository;
import ua.chnu.gym.repository.WorkoutRepository;
import ua.chnu.gym.service.AuditLogService;
import ua.chnu.gym.service.WorkoutService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Lab 10: автор змін береться з користувача, якого JwtFilter поклав у SecurityContext.
 */
class AuditTests {

    private final AuditorAwareImpl auditorAware = new AuditorAwareImpl();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    /** Те саме, що робить JwtFilter після успішної перевірки токена. */
    private static void loginViaJwt(ua.chnu.gym.user.User user) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
    }

    @Test
    void auditor_isSystem_whenNoAuthentication() {
        assertEquals(Optional.of("system"), auditorAware.getCurrentAuditor());
    }

    @Test
    void auditor_isSystem_forAnonymousUser() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));
        assertEquals(Optional.of("system"), auditorAware.getCurrentAuditor());
    }

    @Test
    void auditor_isEmailFromJwtUser() {
        loginViaJwt(TestUsers.COACH_USER);
        assertEquals(Optional.of("coach@gym.ua"), auditorAware.getCurrentAuditor());
    }

    @Test
    void getMine_searchesByCurrentJwtUser() {
        WorkoutRepository workoutRepository = mock(WorkoutRepository.class);
        WorkoutService service = new WorkoutService(workoutRepository, mock(AuditLogService.class), auditorAware);
        when(workoutRepository.findByCreatedBy("coach@gym.ua")).thenReturn(List.of(new Workout()));

        loginViaJwt(TestUsers.COACH_USER);

        assertEquals(1, service.getMine().size());
        verify(workoutRepository).findByCreatedBy("coach@gym.ua");
    }

    @Test
    void delete_isWrittenToAuditLog() {
        WorkoutRepository workoutRepository = mock(WorkoutRepository.class);
        AuditLogRepository auditLogRepository = mock(AuditLogRepository.class);
        when(auditLogRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        WorkoutService service = new WorkoutService(
                workoutRepository, new AuditLogService(auditLogRepository), auditorAware);

        Workout legDay = Workout.builder().id("42").title("Leg day").build();
        when(workoutRepository.findById("42")).thenReturn(Optional.of(legDay));

        service.delete("42");

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        assertEquals(AuditAction.DELETE, captor.getValue().getAction());
        assertEquals("42", captor.getValue().getWorkoutId());
        assertEquals("Leg day", captor.getValue().getWorkoutTitle());
        verify(workoutRepository).delete(legDay);
    }
}

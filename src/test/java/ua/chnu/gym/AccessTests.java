package ua.chnu.gym;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import ua.chnu.gym.auth.AuthenticationController;
import ua.chnu.gym.auth.AuthenticationService;
import ua.chnu.gym.config.BeansConfiguration;
import ua.chnu.gym.config.SecurityConfig;
import ua.chnu.gym.controller.AuditController;
import ua.chnu.gym.controller.GymController;
import ua.chnu.gym.controller.WorkoutController;
import ua.chnu.gym.jwt.JwtFilter;
import ua.chnu.gym.jwt.JwtService;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.service.AuditLogService;
import ua.chnu.gym.service.WorkoutService;
import ua.chnu.gym.user.User;
import ua.chnu.gym.user.UserDetailsServiceImpl;
import ua.chnu.gym.user.UserRepository;

import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ua.chnu.gym.TestUsers.CLIENT_USER;
import static ua.chnu.gym.TestUsers.COACH_USER;
import static ua.chnu.gym.TestUsers.OWNER_USER;

/**
 * Доступ до API за JWT-токеном у заголовку "Authorization: Bearer ...".
 * Користувачі беруться з замоканого UserRepository, MongoDB не потрібна.
 */
@WebMvcTest(controllers = {WorkoutController.class, GymController.class, AuthenticationController.class,
        AuditController.class})
@Import({SecurityConfig.class, BeansConfiguration.class, UserDetailsServiceImpl.class,
        AuthenticationService.class, JwtService.class, JwtFilter.class})
class AccessTests {

    private static final String WORKOUT_JSON = """
            {"title": "Leg day", "muscleGroup": "LEGS", "durationMinutes": 60, "difficulty": "HARD"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private WorkoutService workoutService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private AuditLogService auditLogService;

    @BeforeEach
    void setUpUsers() {
        TestUsers.stub(userRepository);
    }

    private RequestPostProcessor bearer(User user) {
        String token = jwtService.generateToken(user);
        return request -> {
            request.addHeader("Authorization", "Bearer " + token);
            return request;
        };
    }

    private static RequestPostProcessor rawBearer(String token) {
        return request -> {
            request.addHeader("Authorization", "Bearer " + token);
            return request;
        };
    }

    private static Workout legDay() {
        return Workout.builder().id("1").title("Leg day").muscleGroup("LEGS").durationMinutes(60).difficulty("HARD").build();
    }

    // ---------- логін ----------

    @Test
    void login_withValidCredentials_returnsToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "coach@gym.ua", "password": "coach"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.roles", hasItem("ROLE_ADMIN")));
    }

    @Test
    void login_withWrongPassword_401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "coach@gym.ua", "password": "wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    // ---------- без токена / поганий токен ----------

    @Test
    void noToken_401() throws Exception {
        mockMvc.perform(get("/api/v1/workouts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void garbageToken_401() throws Exception {
        mockMvc.perform(get("/api/v1/workouts").with(rawBearer("not-a-jwt")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredToken_401() throws Exception {
        String expired = new JwtService(
                "c3VwZXItc2VjcmV0LWtleS1mb3ItZ3ltLXNlY3VyaXR5LWxhYnMtand0LXRlc3RzLW11c3QtYmUtbG9uZy1lbm91Z2g=", -1_000)
                .generateToken(COACH_USER);
        mockMvc.perform(get("/api/v1/workouts").with(rawBearer(expired)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void guestHello_withoutToken_200() throws Exception {
        mockMvc.perform(get("/api/v1/gym/hello"))
                .andExpect(status().isOk());
    }

    // ---------- тренування ----------

    @Test
    void client_canListWorkouts_200() throws Exception {
        when(workoutService.getAll()).thenReturn(List.of(legDay()));

        mockMvc.perform(get("/api/v1/workouts").with(bearer(CLIENT_USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Leg day"));
    }

    @Test
    void owner_cannotListWorkouts_403() throws Exception {
        mockMvc.perform(get("/api/v1/workouts").with(bearer(OWNER_USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void coach_canCreateWorkout_201() throws Exception {
        when(workoutService.create(any())).thenReturn(legDay());

        mockMvc.perform(post("/api/v1/workouts")
                        .with(bearer(COACH_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void client_cannotCreateWorkout_403() throws Exception {
        mockMvc.perform(post("/api/v1/workouts")
                        .with(bearer(CLIENT_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isForbidden());

        verify(workoutService, never()).create(any());
    }

    @Test
    void coach_canUpdateWorkout_200() throws Exception {
        when(workoutService.update(eq("1"), any())).thenReturn(legDay());

        mockMvc.perform(put("/api/v1/workouts/1")
                        .with(bearer(COACH_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void client_cannotDeleteWorkout_403() throws Exception {
        mockMvc.perform(delete("/api/v1/workouts/1").with(bearer(CLIENT_USER)))
                .andExpect(status().isForbidden());

        verify(workoutService, never()).delete(any());
    }

    @Test
    void coach_canDeleteWorkout_204() throws Exception {
        mockMvc.perform(delete("/api/v1/workouts/1").with(bearer(COACH_USER)))
                .andExpect(status().isNoContent());

        verify(workoutService).delete("1");
    }

    // ---------- сторінки за ролями ----------

    @Test
    void client_cannotOpenCoachPage_403() throws Exception {
        mockMvc.perform(get("/api/v1/gym/coach").with(bearer(CLIENT_USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void owner_canOpenOwnerPage_200() throws Exception {
        mockMvc.perform(get("/api/v1/gym/owner").with(bearer(OWNER_USER)))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, owner! Here is the gym report."));
    }

    @Test
    void coach_canOpenStaffPage_200() throws Exception {
        mockMvc.perform(get("/api/v1/gym/staff").with(bearer(COACH_USER)))
                .andExpect(status().isOk());
    }

    // ---------- аудит (лаба 10) ----------

    @Test
    void owner_canReadAuditLog_200() throws Exception {
        when(auditLogService.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/audit").with(bearer(OWNER_USER)))
                .andExpect(status().isOk());
    }

    @Test
    void coach_cannotReadFullAuditLog_403() throws Exception {
        mockMvc.perform(get("/api/v1/audit").with(bearer(COACH_USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void coach_canReadWorkoutHistory_200() throws Exception {
        when(auditLogService.getForWorkout("1")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/audit/workouts/1").with(bearer(COACH_USER)))
                .andExpect(status().isOk());
    }

    @Test
    void coach_canSeeOwnWorkouts_200() throws Exception {
        when(workoutService.getMine()).thenReturn(List.of(legDay()));

        mockMvc.perform(get("/api/v1/workouts/my").with(bearer(COACH_USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"));
    }

    @Test
    void client_cannotUseMyWorkouts_403() throws Exception {
        mockMvc.perform(get("/api/v1/workouts/my").with(bearer(CLIENT_USER)))
                .andExpect(status().isForbidden());
    }
}

package ua.chnu.gym;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.chnu.gym.auth.AuthenticationController;
import ua.chnu.gym.auth.AuthenticationService;
import ua.chnu.gym.config.BeansConfiguration;
import ua.chnu.gym.config.SecurityConfig;
import ua.chnu.gym.jwt.JwtService;
import ua.chnu.gym.controller.GymController;
import ua.chnu.gym.controller.WorkoutController;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.service.WorkoutService;
import ua.chnu.gym.user.UserDetailsServiceImpl;
import ua.chnu.gym.user.UserRepository;

import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ua.chnu.gym.TestUsers.CLIENT;
import static ua.chnu.gym.TestUsers.COACH;
import static ua.chnu.gym.TestUsers.OWNER;

/**
 * Тести доступу до API для ролей coach (ADMIN), client (USER), owner (SUPERADMIN).
 * Користувачі тепер беруться з UserRepository (замоканого), тому MongoDB для тестів не потрібна.
 */
@WebMvcTest(controllers = {WorkoutController.class, GymController.class, AuthenticationController.class})
@Import({SecurityConfig.class, BeansConfiguration.class, UserDetailsServiceImpl.class,
        AuthenticationService.class, JwtService.class})
class AccessTests {

    private static final String WORKOUT_JSON = """
            {"title": "Leg day", "muscleGroup": "LEGS", "durationMinutes": 60, "difficulty": "HARD"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkoutService workoutService;

    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setUpUsers() {
        TestUsers.stub(userRepository);
    }

    private static Workout legDay() {
        return Workout.builder().id("1").title("Leg day").muscleGroup("LEGS").durationMinutes(60).difficulty("HARD").build();
    }

    // ---------- автентифікація ----------

    @Test
    @WithAnonymousUser
    void anonymous_cannotListWorkouts_401() throws Exception {
        mockMvc.perform(get("/api/v1/workouts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPassword_401() throws Exception {
        mockMvc.perform(get("/api/v1/workouts").with(httpBasic(COACH, "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithAnonymousUser
    void anonymous_canSeeGuestHello_200() throws Exception {
        mockMvc.perform(get("/api/v1/gym/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Welcome to the gym, guest!"));
    }

    // ---------- читання тренувань ----------

    @Test
    void client_canListWorkouts_200() throws Exception {
        when(workoutService.getAll()).thenReturn(List.of(legDay()));

        mockMvc.perform(get("/api/v1/workouts").with(httpBasic(CLIENT, "client")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Leg day"));
    }

    @Test
    void owner_cannotListWorkouts_403() throws Exception {
        mockMvc.perform(get("/api/v1/workouts").with(httpBasic(OWNER, "owner")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = COACH, roles = "ADMIN")
    void coach_canReadOneWorkout_200() throws Exception {
        when(workoutService.getById("1")).thenReturn(legDay());

        mockMvc.perform(get("/api/v1/workouts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.muscleGroup").value("LEGS"));
    }

    // ---------- зміна тренувань ----------

    @Test
    void coach_canCreateWorkout_201() throws Exception {
        when(workoutService.create(any())).thenReturn(legDay());

        mockMvc.perform(post("/api/v1/workouts")
                        .with(httpBasic(COACH, "coach"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"));
    }

    @Test
    void coach_withoutCsrf_cannotCreateWorkout_403() throws Exception {
        mockMvc.perform(post("/api/v1/workouts")
                        .with(httpBasic(COACH, "coach"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isForbidden());

        verify(workoutService, never()).create(any());
    }

    @Test
    void client_cannotCreateWorkout_403() throws Exception {
        mockMvc.perform(post("/api/v1/workouts")
                        .with(httpBasic(CLIENT, "client"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isForbidden());

        verify(workoutService, never()).create(any());
    }

    @Test
    void coach_canUpdateWorkout_200() throws Exception {
        when(workoutService.update(eq("1"), any())).thenReturn(legDay());

        mockMvc.perform(put("/api/v1/workouts/1")
                        .with(httpBasic(COACH, "coach"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void client_cannotDeleteWorkout_403() throws Exception {
        mockMvc.perform(delete("/api/v1/workouts/1")
                        .with(httpBasic(CLIENT, "client"))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(workoutService, never()).delete(any());
    }

    @Test
    void coach_canDeleteWorkout_204() throws Exception {
        mockMvc.perform(delete("/api/v1/workouts/1")
                        .with(httpBasic(COACH, "coach"))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(workoutService).delete("1");
    }

    // ---------- привітання за ролями ----------

    @Test
    @WithMockUser(username = CLIENT, roles = "USER")
    void client_cannotOpenCoachPage_403() throws Exception {
        mockMvc.perform(get("/api/v1/gym/coach"))
                .andExpect(status().isForbidden());
    }

    @Test
    void owner_canOpenOwnerPage_200() throws Exception {
        mockMvc.perform(get("/api/v1/gym/owner").with(httpBasic(OWNER, "owner")))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, owner! Here is the gym report."));
    }

    @Test
    @WithMockUser(username = COACH, roles = "ADMIN")
    void coach_canOpenStaffPage_200() throws Exception {
        mockMvc.perform(get("/api/v1/gym/staff"))
                .andExpect(status().isOk());
    }

    // ---------- логін (лаба 7) ----------

    @Test
    @WithAnonymousUser
    void login_withValidCredentials_200() throws Exception {
        mockMvc.perform(post("/api/v1/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "coach@gym.ua", "password": "coach"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ivan Petrenko"))
                .andExpect(jsonPath("$.roles", hasItem("ROLE_ADMIN")))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @WithAnonymousUser
    void login_withWrongPassword_401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "coach@gym.ua", "password": "wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}

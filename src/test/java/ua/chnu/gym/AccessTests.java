package ua.chnu.gym;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.chnu.gym.config.SecurityConfig;
import ua.chnu.gym.controller.GymController;
import ua.chnu.gym.controller.WorkoutController;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.service.WorkoutService;

import java.util.List;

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

/**
 * Lab 6: тести доступу до API для ролей coach (ADMIN), client (USER), owner (SUPERADMIN).
 * Сервіс підмінено моком, тому MongoDB для тестів не потрібна.
 */
@WebMvcTest(controllers = {WorkoutController.class, GymController.class})
@Import(SecurityConfig.class)
class AccessTests {

    private static final String WORKOUT_JSON = """
            {"title": "Leg day", "muscleGroup": "LEGS", "durationMinutes": 60, "difficulty": "HARD"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkoutService workoutService;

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
        mockMvc.perform(get("/api/v1/workouts").with(httpBasic("coach", "wrong")))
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

        mockMvc.perform(get("/api/v1/workouts").with(httpBasic("client", "client")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Leg day"));
    }

    @Test
    void owner_cannotListWorkouts_403() throws Exception {
        mockMvc.perform(get("/api/v1/workouts").with(httpBasic("owner", "owner")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "coach", roles = "ADMIN")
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
                        .with(httpBasic("coach", "coach"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"));
    }

    @Test
    void coach_withoutCsrf_cannotCreateWorkout_403() throws Exception {
        mockMvc.perform(post("/api/v1/workouts")
                        .with(httpBasic("coach", "coach"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isForbidden());

        verify(workoutService, never()).create(any());
    }

    @Test
    void client_cannotCreateWorkout_403() throws Exception {
        mockMvc.perform(post("/api/v1/workouts")
                        .with(httpBasic("client", "client"))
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
                        .with(httpBasic("coach", "coach"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(WORKOUT_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void client_cannotDeleteWorkout_403() throws Exception {
        mockMvc.perform(delete("/api/v1/workouts/1")
                        .with(httpBasic("client", "client"))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(workoutService, never()).delete(any());
    }

    @Test
    void coach_canDeleteWorkout_204() throws Exception {
        mockMvc.perform(delete("/api/v1/workouts/1")
                        .with(httpBasic("coach", "coach"))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(workoutService).delete("1");
    }

    // ---------- привітання за ролями ----------

    @Test
    @WithMockUser(username = "client", roles = "USER")
    void client_cannotOpenCoachPage_403() throws Exception {
        mockMvc.perform(get("/api/v1/gym/coach"))
                .andExpect(status().isForbidden());
    }

    @Test
    void owner_canOpenOwnerPage_200() throws Exception {
        mockMvc.perform(get("/api/v1/gym/owner").with(httpBasic("owner", "owner")))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, owner! Here is the gym report."));
    }

    @Test
    @WithMockUser(username = "coach", roles = "ADMIN")
    void coach_canOpenStaffPage_200() throws Exception {
        mockMvc.perform(get("/api/v1/gym/staff"))
                .andExpect(status().isOk());
    }
}

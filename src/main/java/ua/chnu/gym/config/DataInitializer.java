package ua.chnu.gym.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import ua.chnu.gym.model.Workout;
import ua.chnu.gym.repository.WorkoutRepository;

import java.util.List;

/**
 * Заповнює порожню БД демонстраційними тренуваннями.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final WorkoutRepository workoutRepository;

    @Override
    public void run(String... args) {
        if (workoutRepository.count() > 0) {
            return;
        }
        workoutRepository.saveAll(List.of(
                Workout.builder().title("Full body starter").muscleGroup("FULL_BODY").durationMinutes(45).difficulty("EASY").build(),
                Workout.builder().title("Leg day").muscleGroup("LEGS").durationMinutes(60).difficulty("HARD").build(),
                Workout.builder().title("Push: chest & triceps").muscleGroup("CHEST").durationMinutes(50).difficulty("MEDIUM").build()
        ));
    }
}
